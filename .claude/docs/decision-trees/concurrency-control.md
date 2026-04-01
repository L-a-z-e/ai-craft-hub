## 한정 수량 판매 시스템 설계

### 언제 이 판단이 필요한가
- 선착순 쿠폰, 타임딜, 한정판 상품 등 한정 수량에 대량 동시 요청이 예상되는 시스템 설계 시
- "재고 N개에 동시 요청 M건"에서 M >> N인 상황

### 판단 기준 (순서대로 체크)

```
한정 수량에 대량 동시 요청 — 어떻게 설계하나?
│
├─ [1] 동시 요청 규모는?
│   │
│   ├─ 수십~수백 건
│   │  └→ DB atomic UPDATE (UPDATE stock SET qty = qty - 1 WHERE id = ? AND qty >= 1)
│   │     - 가장 단순, Redis 불필요
│   │     - 적용: 관리자 재고 조정, 소규모 이벤트
│   │
│   ├─ 수천~수만 건
│   │  └→ Redis Lua Script로 원자적 차감
│   │     - DB는 커넥션 풀 고갈 위험
│   │     - Circuit Breaker + DB Fallback 필수
│   │     - 적용: 일반 타임딜, 중규모 쿠폰 이벤트
│   │
│   └─ 수만 건 이상
│      └→ 앞단에 대기열(Virtual Waiting Room) 배치
│         - Redis도 직접 받으면 부하
│         - 3단계 방어선 전체 필요
│         - 적용: 대형 플랫폼 이벤트, 콘서트 티켓팅
│
├─ [2] 재고 차감 방식은?
│   │
│   ├─ 단일 서버
│   │  └→ synchronized / ReentrantLock
│   │     - 분산 잠금 불필요
│   │
│   ├─ 다중 서버 + 단순 차감 (카운터)
│   │  └→ Redis Lua Script (잠금 없이 원자적)
│   │     - TOCTOU 구조적 제거
│   │     - 주의: Cluster에서 CROSSSLOT (Hash Tag 또는 보상 트랜잭션)
│   │
│   └─ 다중 서버 + 복잡한 비즈니스 로직
│      └→ Redisson 분산 락
│         - GC pause로 이론적 unsafe → DB 최종 검증 병행
│         - waitTime/leaseTime 설계 필수
│
├─ [3] Redis 장애 대비는?
│   │
│   ├─ 고가용성 구성
│   │  ├─ 데이터 < 16GB → Sentinel (단순, Lua 제약 없음)
│   │  └─ 데이터 > 16GB 또는 분산 필요 → Cluster
│   │
│   ├─ Fallback
│   │  ├─ Circuit Breaker (Resilience4j): 실패율 60% → OPEN → Redis 차단
│   │  ├─ DB atomic UPDATE (SELECT FOR UPDATE 아님!)
│   │  └─ 과부하 시: 판매 일시 중지 (Graceful Degradation)
│   │
│   └─ 복구
│      └→ Eager Loading: DB 최신 상태를 Redis에 일괄 적재
│         - 타임딜처럼 소수 상품 + 정합성 중요 → Eager 필수
│
├─ [4] 정합성 보장 수준은?
│   │
│   ├─ 비즈니스 비용으로 판단
│   │  ├─ 재고 (수만 원): 매출 손실 → 1차(즉시보상) + 3차(Reconciler)
│   │  ├─ 결제 (돈 문제): 법적 이슈 → 1차 + 2차(DLQ) + 3차
│   │  └─ 좋아요 수: 무시 가능 → 1차만
│   │
│   └─ 핵심 원칙
│      ├─ DB = Source of Truth
│      ├─ Redis = 빠른 캐시/카운터
│      └─ 불일치 시 항상 DB 기준으로 Redis 보정
│
└─ [5] 트래픽 관리는?
    │
    ├─ 대기열 구현
    │  ├─ Redis Sorted Set (ZADD/ZRANK/ZRANGE)
    │  ├─ Pull 모델: 구매 서버가 여유분만큼 당겨옴
    │  └─ 입장 토큰: TTL 5분
    │
    ├─ 순번 알림
    │  ├─ 소규모 → Short Polling
    │  ├─ 중규모 → SSE (WebFlux 또는 Virtual Thread 필요)
    │  └─ 대규모 → Short Polling + CDN 캐싱 (★ 규모 커지면 단순한 방식이 유리)
    │
    └─ 속도 제어
       ├─ 진입: Token Bucket (버스트 흡수)
       └─ 대기열→구매: Leaky Bucket (백엔드 보호)
```

### 선택지별 요약

| 선택지 | 쓰는 조건 | 장점 | 단점 | 실무 예시 |
|--------|---------|------|------|----------|
| DB atomic UPDATE | 소규모, 단순 | 가장 단순 | 커넥션 고갈 위험 | 관리자 재고 조정 |
| Redis Lua Script | 중규모, 단순 차감 | 가장 빠름, 원자적 | Redis 장애 시 대안 필요 | 타임딜 재고 |
| Redisson 분산 락 | 복잡한 로직 | 유연함 | GC pause 위험, 오버헤드 | Saga 보호 |
| 대기열 + Redis + Kafka | 대규모 | 전체 시스템 보호 | 구현 복잡도 | 콘서트 티켓팅 |

### 내가 겪은/학습한 케이스
- Portal Universe TimeDeal: 한정 수량 타임딜, 수백 건 동시 요청 → Redis Lua Script (4단계 원자적 구매) → k6 400건 동시, Over-selling 0건, DB-Redis 불일치 0건(보상 트랜잭션). Gap: 대기열 없음, DB Fallback 없음, Reconciler 없음
- Portal Universe 일반 주문: Saga 흐름 내 재고 차감 → DB 비관적 락 (SELECT FOR UPDATE) → k6 S2 200 VU 동시, Over-selling 0건. 이유: Saga 트랜잭션과 자연스러운 통합
- 배민 빼빼로데이: Redis Replication Lag → 초과 발급. 교훈: 카운터는 Master에서만
- 카카오커머스: Lua Script 대신 보상 트랜잭션. 이유: Cluster에서 Replica 분산 유지
- 올리브영: 동기 처리 병목 → Redis Pub/Sub + List 비동기화. 성과: 발급량 2.2배
- 컬리: synchronized → Redisson 전환. 교훈: 분산 환경 모든 경로에 락 적용 필수
- Shopify: Leaky Bucket 대기열 + Pod 격리. 규모: 분당 3,200만 요청
- (3/27) 환불 동시성 — 낮은 동시성(수십건) + 외부 PG API 포함: 비관적 락으로 잡으면 PG 타임아웃(5초) 동안 커넥션 점유 → 고갈 위험. 해결: Pre-RPC/RPC/Post-RPC 분리 (Airbnb Orpheus). Pre-RPC에서 비관적 락+refundableAmount 선차감+Refund(PENDING) 생성+커밋+락 해제 → RPC에서 PG 호출(락 없이) → Post-RPC에서 결과 반영/보상. 교훈: 동시성이 낮아도 "락 안에서 외부 호출"은 위험. 락 범위를 DB 트랜잭션으로 좁히고, 외부 호출은 락 밖으로 분리.
