## 배치 병렬 처리 방식 선택

### 언제 이 판단이 필요한가
- 쿼리/I/O 최적화(1~3단계)를 했는데도 배치가 느릴 때
- CPU 사용률이 낮은데(25~30%) 처리 시간이 긴 경우 (I/O 대기로 CPU가 놀고 있음)
- 데이터 규모가 100만 건을 넘어서 단일 스레드로는 한계일 때

### 판단 기준 (순서대로 체크)

```
병렬 처리가 필요하다 — 어떤 방식을 쓸 것인가?
│
├─ 먼저: 병목이 어디인가?
│   │
│   ├─ Processor가 병목 (외부 API 호출, 복잡한 계산)
│   │  └→ Async Processing
│   │     - Reader/Writer는 메인 스레드, Processor만 비동기
│   │     - 외부 API I/O 대기를 병렬화
│   │     - Processor가 단순 계산이면 효과 없음
│   │
│   └─ Reader/Writer가 병목 (DB I/O)
│      │
│      ├─ 데이터 100만 건 이하
│      │  └→ Multi-threaded Step (4~8 스레드)
│      │     - 구현 간단 (taskExecutor + throttleLimit만 추가)
│      │     - Reader synchronized → lock 병목 있지만 소규모면 충분
│      │     - 주의: Reader/Processor/Writer 모두 thread-safe 필요
│      │
│      ├─ 데이터 100만~500만 건
│      │  └→ Multi-threaded (8~16) 먼저 시도
│      │     - 부족하면 Partitioning 전환
│      │     - 전환 판단: 스레드 늘려도 처리량 안 늘면 Reader lock 병목
│      │
│      └─ 데이터 500만 건 이상
│         └→ Partitioning ★ 권장
│            - 각 파티션이 독립 Reader/Processor/Writer 보유
│            - Reader 공유 없음 → lock 없음 → 선형 스케일링
│            - 1천만 건: 순차 10시간 → 8파티션 58분 (10배)
│
├─ Partitioning 선택 시 → 파티션 키는?
│   │
│   ├─ PK(ID) 범위 분할 (기본 권장)
│   │  ├─ min/max 기반: 간단, 갭으로 인한 약간 불균등 허용
│   │  └─ COUNT 기반 경계점: 정확한 N등분 (쿼리 비용 추가)
│   │     SELECT id FROM t ORDER BY id LIMIT 1 OFFSET (total/N)
│   │
│   ├─ 날짜 범위 분할 (정산/로그에 자연스러움)
│   │  └─ 주의: 피크 시간대 편중 → 불균등 가능
│   │
│   └─ 비즈니스 키 분할 (가맹점ID 등)
│      └─ 주의: 데이터 편중(skew) 위험
│         예) 쿠팡이 30% → 해당 파티션만 3배 느림
│         → 전체 완료 시간 = 가장 느린 파티션에 맞춰짐
│
├─ 병렬 처리 시 필수 체크리스트
│   │
│   ├─ 커넥션 풀 크기 충분한가?
│   │  └→ hikari.maximum-pool-size = 파티션/스레드 수 + 5
│   │     부족하면 "Connection not available" → 사실상 순차 실행
│   │
│   ├─ saveState(false) 설정했는가?
│   │  └→ 멀티스레드에서 saveState ON → 위치 덮어쓰기 → 재시작 시 데이터 유실/중복
│   │     대신 멱등성으로 보호:
│   │     - Reader: WHERE status = 'UNPROCESSED' (미처리만 읽기)
│   │     - Writer: 상태 변경 (UNPROCESSED → PROCESSED)
│   │     - 이중 보호: UNIQUE 제약조건
│   │
│   ├─ 데드락 가능성은?
│   │  ├─ Partitioning: 데이터 범위 겹치지 않으므로 안전 ✅
│   │  └─ Multi-threaded: 같은 행 접근 가능 → 주의 ⚠️
│   │
│   └─ downstream 과부하 가능성은?
│      └→ 이벤트 발행 속도가 N배 증가
│         - 배민: 13배 빨라지자 downstream DB CPU 급등
│         - 해결: Chunk마다 throttle (200ms sleep)
│
└─ 단일 JVM 한계를 넘어야 하는가?
   │
   ├─ Remote Partitioning (여러 Worker JVM)
   │  - 각 Worker가 독립 Reader/Processor/Writer
   │  - Master는 메타데이터만 전송 (파티션 범위)
   │  - Kafka/SQS를 미들웨어로 활용
   │
   └─ Remote Chunking (Processor만 분산)
      - Master가 읽기, Worker가 처리+쓰기
      - 실제 데이터를 네트워크로 전송 → I/O 비효율
      - Remote Partitioning보다 비추천
```

### 선택지별 요약

| 방식 | 쓰는 조건 | 장점 | 단점 | 실측 (1천만 건) |
|------|-----------|------|------|----------------|
| Multi-threaded Step | 100만 건 이하, 간단한 구조 | 구현 쉬움 | Reader lock 병목, 스케일링 한계 | 8스레드: 1.5시간 |
| Async Processing | Processor에서 외부 API 호출 | Reader/Writer 순서 보장 | Processor가 병목 아니면 무의미 | 2시간 |
| Partitioning (Local) | 500만 건 이상, DB I/O 병목 | lock 없음, 선형 스케일링 | 파티션 키 설계 필요, 커넥션 풀 관리 | 8파티션: 58분 ★ |
| Remote Partitioning | 단일 JVM 한계 초과 | 수평 확장 가능 | 인프라 복잡도, Worker 관리 | - |

### 면접 답변 핵심 문장

> "배치 병렬화에서 가장 중요한 판단은 Multi-threaded와 Partitioning의 선택입니다. Multi-threaded는 Reader를 공유하므로 synchronized lock이 병목이 되고, Partitioning은 각 파티션이 독립 Reader를 갖기 때문에 lock 없이 선형 스케일링됩니다. 500만 건 이상이면 Partitioning을 권장하고, 파티션 키는 PK 범위 분할이 가장 균등합니다. 병렬화 시 saveState(false)와 멱등성 설계, 커넥션 풀 크기, downstream throttle은 필수 체크리스트입니다."

### Portal Universe Gap 분석

| 항목 | 현재 상태 | 갭 |
|------|----------|-----|
| 병렬 처리 | Reconciler 단일 스레드 | Partitioning 미적용 |
| 파티션 설계 | 없음 | PK 범위 분할 경험 없음 |
| 멱등성 복구 | Order status 기반 skip 가능 | saveState(false) + 멱등성 패턴 미적용 |
| 커넥션 풀 | 기본값 사용 | 병렬 스레드 수 연동 미설정 |

### 내가 겪은/학습한 케이스
- (2026-03-26) 정산 배치 시나리오 학습 → Multi-threaded vs Partitioning 핵심 차이는 "Reader 공유 여부". 파티션 키로 가맹점ID 사용 시 data skew 위험 학습. saveState(false)에서 멱등성으로 실패 복구하는 패턴(WHERE status = 'UNPROCESSED') 학습.
