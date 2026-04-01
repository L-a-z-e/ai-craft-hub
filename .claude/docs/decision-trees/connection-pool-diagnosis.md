# 커넥션 풀 고갈 진단

## 언제 이 판단이 필요한가
- `Connection is not available, request timed out` 에러 발생
- `hikaricp_connections_pending > 0` 지속
- API 응답시간 급등 + DB 쿼리 자체는 빠른 경우

## 판단 기준 (메트릭 기반, 순서대로 체크)

```
커넥션 풀 고갈 의심
│
├─ [1] timeout_total 증가 중인가?
│  └─ YES → 실제 고갈 발생. 아래로 원인 분류
│  └─ NO  → 아직 고갈 아님. 추세만 모니터링
│
├─ [2] usage_seconds (커넥션 사용 시간) 확인
│  │
│  ├─ 평균 > 1초 + slow_query_log에 풀스캔 있음
│  │  └→ 원인: Slow Query
│  │     → 인덱스 추가, 쿼리 최적화, Statement Timeout 설정
│  │
│  ├─ 평균 > 1초 + 쿼리 자체는 빠름 (수 ms)
│  │  └→ 원인: Long Transaction (트랜잭션 안에 외부 호출 등)
│  │     → @Transactional 범위 축소 (→ transaction-scope-design 트리)
│  │     → OSIV 확인 (true면 false로)
│  │
│  └─ 평균 정상 (< 100ms)인데 고갈?
│     └→ [3]번으로
│
├─ [3] active가 서서히 올라가서 안 내려오는가?
│  │
│  ├─ YES (active ↑, idle → 0, 반납 안 됨)
│  │  └→ 원인: Connection Leak
│  │     → leakDetectionThreshold 활성화 (2000ms)
│  │     → 로그에서 획득 스택트레이스 확인
│  │     → try-with-resources 누락, 비동기 커넥션 전달 점검
│  │
│  └─ NO (active가 갑자기 max에 찍히고 전부 멈춤)
│     └→ [4]번으로
│
├─ [4] pending = maximumPoolSize이고 아무것도 안 풀리는가?
│  │
│  ├─ YES (모든 스레드가 커넥션 잡고 + 추가 커넥션 요청)
│  │  └→ 원인: Nested Transaction Deadlock
│  │     → REQUIRES_NEW 사용처 확인
│  │     → @GeneratedValue(AUTO) → IDENTITY로 변경 검토
│  │     → Pool = Tn × (Cm - 1) + 1 공식으로 최소 크기 확인
│  │
│  └─ NO
│     └→ [5]번으로
│
└─ [5] Pool Size 자체가 부족한가?
   ├─ 기본값(10) 그대로 사용 중
   │  └→ 원인: Sizing 실수
   │     → (core×2)+spindle 공식으로 재산정
   │     → 부하 테스트로 검증
   │
   └─ 공식대로 설정했는데도 부족
      └→ 근본 원인은 다른 곳 (쿼리, 아키텍처)
         → 캐시로 DB 접근 자체 줄이기
         → Read Replica / CQRS
         → 커넥션 프록시 (PgBouncer)
```

## 선택지별 요약

| 원인 | 핵심 탐지 신호 | 1차 조치 | 근본 해결 |
|------|---------------|----------|-----------|
| Slow Query | usage ↑ + slow_query_log | Statement Timeout | 인덱스/쿼리 최적화 |
| Long Transaction | usage ↑ + 쿼리는 빠름 | @Tx 범위 축소 | 외부 호출 분리, OSIV=false |
| Connection Leak | active ↑↑, idle→0 고정 | leak detection 켜기 | 코드 수정 (try-with-resources) |
| Nested Deadlock | pending = max, 전부 멈춤 | Pool 크기 공식 적용 | REQUIRES_NEW 제거 → 이벤트 기반 |
| Sizing 실수 | 기본값 사용 + pending 상시 | 공식 기반 재산정 | 부하 테스트 + 모니터링 피드백 |

## 면접 핵심 문장
"커넥션 풀 고갈은 원인이 아니라 증폭기입니다. 먼저 메트릭으로 usage, active, pending을 확인하여 5대 원인 중 어디에 해당하는지 분류하고, 원인별로 대응합니다."

## 내가 겪은/학습한 케이스
- (2026-03-29) 커넥션 풀 고갈 시나리오 학습: 5대 원인 분류 체계 수립. 우아한형제들 Nested Deadlock(SequenceGenerator), 사람인 JPA 46만 건 OOM→연쇄 고갈, 넷마블 WAS설정 그대로 적용, Yun Blog 기본값10의 한계, OSIV 기본값 함정. 메트릭 기반 진단 흐름도 작성.
