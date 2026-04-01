# 캐시 장애 대응

## 언제 이 판단이 필요한가
- 캐시를 도입한 후 "캐시가 정상 동작하지 않을 때" 어떻게 방어할지 결정할 때
- 캐시 만료, 캐시 서버 장애, 트래픽 집중 등 비정상 상황 설계 시
- 면접에서 "캐시 쓰면 되죠" → "그럼 캐시가 만료되면?" 대응

---

## 판단 기준 (순서대로 체크)

```
캐시가 정상 동작하지 않는 상황 → 어떤 패턴인가?
│
├─ [1] Cache Stampede (Thundering Herd)
│   │  "인기 키 1개 만료 → 수백 건이 동시에 DB 조회"
│   │
│   ├─ 서로 다른 키가 동시 만료?
│   │  └→ TTL Jitter: TTL + random(0~30초)
│   │     - 가장 간단, 기본으로 항상 적용
│   │
│   └─ 같은 키 1개의 만료?
│      ├─ 응답 지연 허용 (50ms+)?
│      │  └→ 분산 락 (Redis SETNX)
│      │     - 1건만 DB 조회, 나머지 대기 → 캐시 재확인
│      │     - 가장 확실, DB 조회 1건 보장
│      │
│      ├─ Non-blocking 필요 (지연 불허)?
│      │  └→ PER (Probabilistic Early Recomputation)
│      │     - TTL 만료 전 확률적으로 미리 갱신
│      │     - PER + 분산 락 조합이 실무 패턴
│      │     - PER이 "언제", 락이 "1건만" 보장
│      │
│      └─ 인기 상품 Top N이 명확?
│         └→ 백그라운드 갱신: TTL 무한 + 스케줄러 주기 갱신
│            - Stampede 원천 차단
│            - 갱신 주기만큼 데이터 지연 감수
│
├─ [2] Cache Penetration
│   │  "DB에 없는 키로 반복 조회 → 캐시 항상 미스 → DB 직격"
│   │
│   ├─ 같은 ID가 반복되는 패턴?
│   │  └→ 널 오브젝트 캐싱 (대부분 이걸로 충분)
│   │     - DB 결과 null → "없음" 캐시 (짧은 TTL 60초)
│   │     - 간단, 즉시 적용 가능
│   │
│   └─ 매번 다른 ID로 공격 (악의적)?
│      └→ Bloom Filter
│         - 비트 배열로 존재 여부 O(1) 판별
│         - "없다" → 확실히 없음 (완벽 차단)
│         - "있다" → 있을 수도 (False Positive, DB 1회)
│         - 1억 ID, 오탐 1% → ~120MB 고정
│         - 단점: 삭제 불가 → 주기적 재구축 필요
│         - 쿠팡급 아니면 널 캐싱이면 됨
│
├─ [3] Cache Avalanche (캐시 눈사태)
│   │  "대량 키 동시 만료 OR 캐시 서버 장애 → 전체 DB 폭주"
│   │
│   ├─ 대량 키 동시 만료?
│   │  └→ TTL Jitter (Stampede 해결과 동일)
│   │     + 자정 일괄 갱신 같은 패턴 피하기
│   │
│   ├─ Redis 서버 장애?
│   │  └→ Redis HA (Cluster + Sentinel)
│   │     - Master 장애 → Sentinel이 Replica 승격
│   │     - 단일 장애점 제거
│   │
│   └─ 장애 발생 시 서비스 보호?
│      ├→ L1 캐시가 버퍼 (TTL 동안 버팀)
│      ├→ Circuit Breaker → DB 요청량 제한
│      └→ Graceful Degradation
│         - 핵심 기능만 DB 허용
│         - 리뷰, 추천, 연관상품 일시 중단
│
└─ [4] Hot Key
   │  "특정 키에 트래픽 극단적 집중 → Redis 단일 노드 과부하"
   │
   ├─ L1 로컬 캐시 있는가?
   │  └→ YES: L1이 대부분 흡수 → 문제 해결
   │     - 다단계 캐시 설계의 부수 효과
   │
   └─ L1 없거나 부족?
      ├→ 키 분산: product:123:1, :2, :3
      │  → 랜덤 선택 → N개 노드에 부하 분산
      │  → 갱신 시 N개 키 전부 갱신 필요
      │
      └→ Redis Read Replica
         → Master 쓰기, Replica N대 읽기
```

---

## 패턴 요약

| 패턴 | 핵심 원인 | 1차 대응 | 2차 대응 |
|------|-----------|----------|----------|
| Stampede | 인기 키 1개 만료 | 분산 락 | PER + 분산 락 |
| Penetration | 없는 키 반복 조회 | 널 오브젝트 캐싱 | Bloom Filter |
| Avalanche | 대량 동시 만료/서버 장애 | TTL Jitter + Redis HA | L1 버퍼 + Degradation |
| Hot Key | 1개 키 극단 집중 | L1 캐시 | 키 분산 |

**핵심**: 다단계 캐시(L1+L2)가 Stampede + Hot Key + Avalanche를 동시에 방어. L1이 가장 강력한 단일 방어책.

## 내가 겪은/학습한 케이스

- (2026-03-28) 상품 상세 초당 5만: L1(Caffeine)이 Stampede와 Hot Key를 동시에 방어하는 효과 학습. 토스 TTL Jitter(0~10초) + 널 오브젝트 패턴, 분산 락(RedLock) 사례. PER은 단독 부족 → PER + 분산 락 조합이 실무 패턴. Bloom Filter는 쿠팡급에서만 필요, 일반적으론 널 캐싱 충분.
- (2026-03-28) 실시간 스트리밍 파이프라인: CDN Thundering Herd — 인기 라이브 시작 시 10만 명이 동시에 첫 세그먼트 요청 → Edge 캐시에 없으면 전부 Origin으로. 해결: Origin Shield가 동일 요청 병합(10만→1). CDN Edge 장애: DNS Health Check → 다른 Edge로 라우팅 + 플레이어 버퍼(18초)로 끊김 방지. Multi-CDN Failover(CloudFront+Akamai+Fastly 병행).
