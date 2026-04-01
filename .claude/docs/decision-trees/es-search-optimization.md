# Elasticsearch 검색 성능 튜닝

## 언제 이 판단이 필요한가
- ES 검색 latency가 SLA를 초과할 때 (p99 > 200ms)
- 인덱싱 후 검색 반영이 느릴 때
- ES 클러스터의 CPU/메모리/디스크 사용률이 높을 때

## 판단 기준 (순서대로 체크)

```
ES 검색이 느리다 → 어디가 병목인가?
│
├─ [1] 쿼리 자체가 느린가? (Slow Query Log 확인)
│   │
│   ├─ Painless Script가 정렬/집계에 사용됨
│   │  └→ 인덱싱 시 미리 계산해서 필드에 저장
│   │     - Script: 매칭 문서마다 실행 = O(N) — 매 검색마다
│   │     - Stored field: 읽기만 = O(1) — 인덱싱 시 1회 계산
│   │     - 배민: Painless → Lucene Payload로 전환
│   │
│   ├─ match 대신 filter로 바꿀 수 있는 조건
│   │  └→ bool query의 filter 절로 이동
│   │     - filter: 점수 계산 안 함 + Query Cache 적중
│   │     - must: 매번 BM25 점수 계산
│   │     - 카테고리, 가격 범위, 상태값 → filter
│   │
│   ├─ _source에서 불필요한 필드 반환
│   │  └→ _source filtering으로 필요한 필드만
│   │     - 네트워크 + 메모리 절약
│   │
│   └─ wildcard/regex 쿼리 사용
│      └→ 가능하면 match/term으로 대체
│         - wildcard는 모든 term을 순회 → 느림
│
├─ [2] Shard 설계가 적절한가?
│   │
│   ├─ Shard 크기가 너무 큰가? (> 50GB)
│   │  └→ Shard 수 늘리기
│   │     - 적정: 10~50GB per shard
│   │     - 배민: 4→8 shard → p50 -11%, p99 -15%
│   │
│   ├─ Shard 수가 너무 많은가? (> 20/node/heap GB)
│   │  └→ 줄이기 (오버헤드: 메모리, 파일 핸들, 코디네이션)
│   │
│   ├─ Shard가 특정 노드에 쏠림 (핫스팟)
│   │  └→ Shard 수 = Hot 노드 수의 배수로 설정
│   │     - 토스: "프라이머리 샤드 수 = Hot 노드 수"
│   │
│   └─ 검색 대상 Shard를 줄일 수 있는가?
│      └→ routing 활용
│         - 카테고리별 routing → 1개 Shard만 검색
│         - 전체 Shard scatter 제거 → latency 감소
│
├─ [3] Segment/Refresh 설정이 적절한가?
│   │
│   ├─ refresh_interval (기본 1초)
│   │  ├─ 커머스 검색: 5~30초 (수 초 지연 수용)
│   │  ├─ 로그/모니터링: 30~60초 (지연 OK)
│   │  └→ Segment 생성 빈도 감소 → Merge 감소 → CPU/Disk 절약
│   │
│   ├─ flush_threshold_size (기본 512MB)
│   │  └→ 1GB로 늘리기 (토스: 플러시 빈도 감소)
│   │
│   └─ Segment 수가 과도하게 많음
│      └→ force merge (읽기 전용 인덱스에만)
│         - 주의: 쓰기 중인 인덱스에는 하지 말 것
│
├─ [4] Analyzer 설정이 적절한가? (한국어)
│   │
│   ├─ Standard Analyzer 사용 중 (한국어 미지원)
│   │  └→ Nori Analyzer로 전환
│   │
│   ├─ Nori decompound_mode 선택:
│   │  ├─ none: 복합어 분해 안 함 → 검색 누락 가능
│   │  ├─ discard (기본): 원본 제거 → "삼성전자" 검색 불가
│   │  └→ mixed (추천): 원본 + 분해 모두 저장
│   │
│   ├─ 불용어/품사 필터링:
│   │  └→ nori_part_of_speech로 조사/어미 제거
│   │     - 인덱스 크기 감소 + 검색 노이즈 감소
│   │
│   └─ 동의어 사전:
│      └→ synonym filter 추가
│         - "핸드폰" = "스마트폰" = "휴대폰"
│         - 인덱스 시 vs 검색 시 적용 선택 가능
│
└─ [5] 클러스터 스케일링이 필요한가?
    │
    ├─ 소규모 (< 1000만 문서, < 1K QPS):
    │  └→ 3 nodes (master+data 겸용)
    │
    ├─ 중규모 (1000만~1억, 1K~10K QPS):
    │  └→ master 3 + data 2+ (Hot-Warm 아키텍처)
    │
    └─ 대규모 (> 1억, > 10K QPS):
       └→ master 3 + hot + warm + coordinating nodes
          - 인덱스 파티셔닝 (카테고리/시간)
```

## 선택지별 요약

| 튜닝 포인트 | 효과 | 비용 | 우선순위 |
|------------|------|------|---------|
| Script → Stored field | CPU 절약, latency 감소 | 인덱싱 로직 변경 | 높음 |
| must → filter | Query Cache 활용 | 쿼리 변경만 | 높음 |
| Shard 크기 조절 | p50/p99 개선 | 리인덱싱 필요 | 중간 |
| refresh_interval 늘리기 | Segment/Merge 감소 | NRT 지연 증가 | 높음 |
| Nori Analyzer 적용 | 한국어 검색 품질 | 리인덱싱 필요 | 필수 |
| routing 활용 | 검색 Shard 수 감소 | 인덱싱/검색 모두 수정 | 상황별 |

## 내가 겪은/학습한 케이스
- (2026-03-30) 검색 API 최적화: 배민 5천만 상품 — Painless→Payload(O(N)→O(1)), 샤드 4→8(p99 -15%), 인덱스 분리(인덱싱-검색 간섭 제거). 토스 170억건/일 — refresh 60초, flush 1GB, Shard수=Hot노드수. 다나와 — BulkProcessor+백프레셔로 동적 색인 부하 해결.

## 면접 답변 핵심
> "ES 검색 튜닝은 쿼리 최적화 → Shard 설계 → Segment 관리 순서로 접근합니다. 가장 흔한 실수는 정렬에 Painless Script를 쓰는 건데, 모든 매칭 문서에 O(N) 실행되므로 인덱싱 시 미리 계산해야 합니다. 점수가 필요 없는 조건은 filter로 옮기면 Query Cache를 활용할 수 있고, refresh_interval을 늘려 불필요한 Segment 생성을 줄이는 것도 기본입니다."
