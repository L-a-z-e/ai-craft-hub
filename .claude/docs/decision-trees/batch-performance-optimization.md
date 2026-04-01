## 배치 성능 최적화 방식 선택

### 언제 이 판단이 필요한가
- 배치 처리 시간이 허용 윈도우를 초과할 때 (정산 배치 3시간 → 30분 목표 등)
- 데이터 증가로 기존 배치가 점점 느려질 때
- "배치가 느리다"고 할 때 어디부터 손대야 하는지

### 판단 기준 (순서대로 체크)

```
배치가 느리다 — 어디부터 최적화하나?
│
│  ★ 핵심 원칙: "쿼리/I/O 최적화 → 배치 튜닝 → 병렬처리 → 아키텍처 변경"
│     카카오페이: "병렬 처리로 구조를 크게 변경하기 전에,
│                 I/O를 묶는 간단한 변경으로도 큰 성능 향상을 이룰 수 있다"
│
├─ [1단계] Reader가 병목인가? (배치 성능의 80%)
│   │
│   ├─ JpaPagingItemReader 사용 중?
│   │  └→ ZeroOffset 또는 Cursor로 전환
│   │     - OFFSET 제거만으로 25배 개선 (카카오페이 실측)
│   │     - WHERE id > lastId (ZeroOffset, 병렬 가능)
│   │     - DB Cursor (단일 스레드, Connection 점유)
│   │
│   ├─ N+1 문제 발생?
│   │  └→ 연관관계 별도 쿼리로 명시적 일괄 조회
│   │     - 배민: N+1 제거만으로 390분 → 30분 (13배)
│   │     - fetch join 또는 IN 절 배치 로딩
│   │
│   └─ 불필요한 데이터 읽기?
│      └→ 변경 감지 로직 추가 (변경된 건만 처리)
│         - 배민: D-1~D+2 무조건 재생성 → 변경분만 처리
│
├─ [2단계] Writer가 병목인가?
│   │
│   ├─ JPA Dirty Checking으로 단건 UPDATE?
│   │  └→ JdbcTemplate.batchUpdate()로 전환
│   │     - UPDATE N개 × RTT N회 → UPDATE N개 × RTT 1회
│   │     - 영속성 컨텍스트 스냅샷 비교 비용도 제거
│   │
│   ├─ 같은 값으로 UPDATE하는 그룹이 있나?
│   │  └→ In Update (WHERE id IN (...))
│   │     - 700건 개별 UPDATE → 1건 IN UPDATE
│   │
│   ├─ INSERT가 느린가?
│   │  ├─ IDENTITY 전략? → JDBC batchUpdate() 직접 사용 (29배↑)
│   │  ├─ JPA 필수? → SEQUENCE + allocationSize (500+)
│   │  └→ 공통: rewriteBatchedStatements=true 필수 (38배↑)
│   │
│   └─ 외부 API 단건 호출?
│      └→ 벌크 API 전환 (최우선) 또는 병렬 호출 (RxKotlin, CompletableFuture)
│
├─ [3단계] 배치 내부 튜닝
│   │
│   ├─ Chunk Size 적절한가?
│   │  └→ 100~1,000 권장. fetchSize와 일치시키기
│   │     - 1,000 이상은 성능 향상 거의 없음
│   │     - 카카오페이: "5,000보다 1,000이 더 좋은 성능"
│   │
│   └─ Projection 사용하는가?
│      └→ 엔티티 대신 DTO/Projection 조회
│         - 영속성 컨텍스트 비용 완전 제거
│
├─ [4단계] 병렬 처리 (→ batch-parallel-processing.md 참조)
│   └→ 1~3단계로 부족할 때만 도입
│      - 쿼리 최적화 없이 병렬만 하면 효과 제한적
│      - 예: 3시간 → 병렬만(30분) vs 최적화+병렬(6분)
│
└─ [5단계] 아키텍처 변경 (최후 수단)
    ├─ 수억 건 이상 → Spark/Flink 전환
    ├─ 실시간 처리 가능 → 이벤트 드리븐 + 배치 하이브리드
    └─ 분산 배치 → Remote Partitioning (Kafka/SQS 미들웨어)
```

### 선택지별 요약

| 단계 | 기법 | 개선 배율 (실측) | 비용 | 적용 조건 |
|------|------|----------------|------|-----------|
| 1단계 | ZeroOffset Reader | 25배 | 낮음 | JpaPaging 사용 중 |
| 1단계 | N+1 제거 | 13배 | 낮음 | 연관관계 지연 로딩 |
| 2단계 | JDBC Batch Write | 9~10배 | 중간 | JPA Writer 사용 중 |
| 2단계 | rewriteBatchedStatements | 38배 | 낮음 (설정 1줄) | MySQL + INSERT 다수 |
| 3단계 | Chunk Size 튜닝 | 2~3배 | 낮음 | 기본값(10) 사용 중 |
| 4단계 | Partitioning | 8~10배 | 높음 | 500만 건 이상 |
| 5단계 | Spark/Flink | - | 매우 높음 | 수억 건 이상 |

### 면접 답변 핵심 문장

> "배치 최적화는 쿼리/I/O부터 시작합니다. Reader의 OFFSET을 ZeroOffset으로 바꾸는 것만으로 25배, N+1 제거로 13배 개선이 가능합니다. 병렬 처리는 이런 기본 최적화 이후에 도입해야 효과가 극대화됩니다. 카카오페이도 '구조 변경 전에 I/O를 묶는 간단한 변경이 먼저'라고 했습니다."

### Portal Universe Gap 분석

| 항목 | 현재 상태 | 갭 |
|------|----------|-----|
| 배치 처리 | flash-sale Reconciler는 단순 스케줄러 (Spring Batch 미사용) | Chunk/Reader/Writer 패턴 미적용 |
| Reader 최적화 | JPA findAll 사용 | ZeroOffset 미적용 |
| Writer 최적화 | JPA save 사용 | JDBC Batch 미적용 |
| 병렬 처리 | 단일 스레드 | Partitioning 미적용 |

### 내가 겪은/학습한 케이스
- (2026-03-26) 정산 배치 시나리오 학습 → 카카오페이/배민 실측 데이터 기반으로 최적화 우선순위 체계화. "Reader가 80%"라는 통찰이 핵심. 병렬 전에 쿼리 최적화가 먼저인 이유를 수치로 확인.
