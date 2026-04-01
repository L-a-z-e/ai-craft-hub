# 캐시 계층 설계

## 언제 이 판단이 필요한가
- 읽기 트래픽이 DB 처리 한계를 초과할 때
- "캐시를 어디에 둘 것인가"를 결정해야 할 때
- 기존 단일 캐시(Redis만)로는 부족할 때

---

## 판단 기준 (순서대로 체크)

```
트래픽이 DB 한계를 초과한다 → 캐시 도입
│
├─ [1] 먼저: 단일 Redis로 충분한가?
│   ├─ 요청 ~1만 QPS 이하 + 서버 1~3대
│   │  └→ Redis 단독 (Cache-Aside) 으로 충분
│   │     - 구현 간단, @Cacheable 한 줄
│   │     - 이 단계에서 복잡하게 갈 이유 없음
│   │
│   └─ 요청 수만 QPS + 서버 다수 + 지연 민감
│      └→ L1(Local) + L2(Redis) 다단계 필요 → [2]번으로
│
├─ [2] L1(로컬 캐시) 추가
│   ├─ 왜 필요? Redis도 네트워크 I/O 있음 (~500μs)
│   │  L1은 같은 JVM (~1μs) → 500배 빠름
│   │  + Redis 장애 시 L1이 버퍼 역할
│   │
│   ├─ L1 라이브러리 선택:
│   │  └→ Caffeine (사실상 표준)
│   │     - Window TinyLFU: 최고 히트율
│   │     - Spring Boot 기본 지원
│   │     - 주의: scheduler 수동 설정 필수
│   │
│   ├─ L1 TTL 설계:
│   │  ├─ L1 TTL < L2 TTL (원칙)
│   │  ├─ 실시간 중요 데이터 (가격, 재고): 10초
│   │  ├─ 일반 데이터 (상품명, 설명): 30~60초
│   │  └─ 거의 안 바뀌는 데이터 (카테고리): 5분
│   │
│   └─ L1 사이즈:
│      ├─ maximumSize로 메모리 제한 (서버 힙의 5~10%)
│      └─ Window TinyLFU가 인기 항목 자동 보호
│
├─ [3] CDN 추가가 필요한가?
│   ├─ 비로그인 사용자 비율 높음 (공개 페이지)
│   │  └→ YES: CDN에서 API 응답 캐시
│   │     - Cache-Control: public, s-maxage=300
│   │     - CDN 히트율 60~90% → Origin 부하 대폭 감소
│   │
│   ├─ 정적 자원 (이미지, JS, CSS)
│   │  └→ 무조건 CDN
│   │     - 해시 파일명 + max-age=31536000 (1년)
│   │
│   ├─ 로그인 사용자 / 개인화 데이터
│   │  └→ CDN 바이패스 (Cache-Control: private)
│   │     - L1 + L2로만 캐시
│   │
│   └─ 글로벌 서비스 (해외 사용자)
│      └→ CDN 필수 (지리적 지연 감소)
│
└─ [4] 데이터 종류별 계층 배치
   ├─ 상품명/설명/이미지URL → CDN + L1(60s) + L2(10m)
   ├─ 가격 → L1(10s) + L2(1m), CDN 짧은 TTL or 바이패스
   ├─ 재고 → Redis 실시간 or DB 직접 (캐시 주의)
   ├─ 리뷰 수/평점 → L1(60s) + L2(5m), Eventual OK
   └─ 장바구니/결제 → 캐시 안 함 (사용자별, 민감)
```

---

## 선택지별 요약

| 계층 | 응답 시간 | 적합 데이터 | 히트율 목표 | 비용 |
|------|-----------|-------------|-------------|------|
| CDN | ~10ms | 정적자원, 공개 API | 60~90% | 트래픽 비용 |
| L1 (Caffeine) | ~1μs | 전체 (서버 메모리 한도) | 80~95% | 메모리 |
| L2 (Redis) | ~500μs | 서버 간 공유 필요 | 95~99% | 인프라 |
| DB | ~5ms | Source of Truth | - | 커넥션 |

## 내가 겪은/학습한 케이스

- (2026-03-28) 상품 상세 초당 5만 요청: CDN(70% 흡수) + L1 Caffeine(90% 히트) + L2 Redis + DB. 최종 DB 부하 50,000→150건(99.7% 감소). 데이터 종류별 계층 분리 필수 (재고는 캐시 주의, 가격은 짧은 TTL). 올리브영 TPS 478%↑, SK 2배↑ 사례.
- (2026-03-28) 실시간 스트리밍 파이프라인: CDN이 영상에서는 L0 역할. Edge(RAM) → Origin Shield → S3 3-tier. 영상 세그먼트는 불변(immutable)이므로 긴 TTL 가능. Hot-Segment Pinning(최신 3개 RAM 고정), Segment Prefetch(다음 세그먼트 미리 Edge로), Origin Shield가 동일 요청 병합(100,000→1). Netflix Open Connect: ISP 내부에 8,000대 Edge 무상 배치.
- (2026-03-30) 검색 API 최적화: ES 내부에도 3종 캐시 계층 존재. ① Request Cache(동일 요청 전체 결과, Shard별, refresh 시 무효화) ② Node Query Cache(filter 비트셋, Segment 변경 시 무효화) ③ OS Page Cache(Segment 파일 RAM 상주, JVM Heap 50% 이하 권장). filter 적극 활용 → Query Cache 적중률↑, refresh_interval 늘리기 → Request Cache 유효기간↑. 검색 결과 캐시는 Zipf 분포 활용(상위 20% = 트래픽 80%) → Redis TTL 5분 + 인기 검색어 warm-up 조합.
