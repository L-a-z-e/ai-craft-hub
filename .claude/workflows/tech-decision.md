---
name: tech-decision
description: "기술 의사결정 시 decision-tree 참조 워크플로우"
pattern: 전문가 풀
agents: [backend, frontend, ai-service, infra]
---

# Tech Decision

## 언제 사용하나
기능 개발, 버그 수정, 리팩토링 중 기술 선택이 필요할 때.
다른 워크플로우(feature-dev, bug-fix) 내에서도 호출 가능.

## Decision Tree 목록
`.claude/docs/decision-trees/` 에 주제별 판단 가이드가 있다.

| 파일명 | 주제 |
|--------|------|
| cache-layer-design | 캐시 계층 설계 |
| cache-consistency | 캐시 일관성 |
| cache-failure-defense | 캐시 장애 방어 |
| pagination-strategy | 페이지네이션 전략 |
| search-infra-selection | 검색 인프라 선택 |
| search-relevance-tuning | 검색 정확도 튜닝 |
| es-search-optimization | ES 검색 최적화 |
| index-design-strategy | 인덱스 설계 |
| read-scaling-strategy | 읽기 확장 전략 |
| data-partitioning-strategy | 데이터 파티셔닝 |
| data-sync-strategy | 데이터 동기화 |
| concurrency-control | 동시성 제어 |
| transaction-scope-design | 트랜잭션 범위 설계 |
| connection-pool-sizing | 커넥션 풀 사이징 |
| connection-pool-diagnosis | 커넥션 풀 진단 |
| batch-parallel-processing | 배치 병렬 처리 |
| batch-performance-optimization | 배치 성능 최적화 |
| async-job-queue-design | 비동기 작업 큐 설계 |
| file-upload-strategy | 파일 업로드 전략 |
| codec-selection | 코덱 선택 |
| streaming-protocol-selection | 스트리밍 프로토콜 |
| transcoding-infra-design | 트랜스코딩 인프라 |
| video-quality-metrics | 비디오 품질 메트릭 |
| autocomplete-design | 자동완성 설계 |
| anomaly-detection-strategy | 이상 탐지 전략 |
| monitoring-stack-selection | 모니터링 스택 |
| log-storage-selection | 로그 저장소 |
| refund-integrity | 환불 무결성 |

## 플로우

### Step 1: 판단 필요 식별
- 현재 작업에서 기술 선택이 필요한 지점을 인식
- 키워드로 decision-tree 파일명 매칭
  - 예: "캐시 설계" → cache-layer-design.md
  - 예: "페이지네이션" → pagination-strategy.md
  - 매칭 없으면 → 가장 가까운 주제 선택 또는 일반 판단

### Step 2: Decision Tree 참조
- `.claude/docs/decision-trees/{matched-file}.md` 읽기
- 판단 기준을 순서대로 체크
- 현재 프로젝트 맥락(트래픽, 규모, 제약)에 맞는 분기 선택

### Step 3: 결정 및 기록
- 선택한 분기와 이유를 context notes에 기록:
  ```
  ## 기술 선택 근거
  ### {주제}
  - 참조: decision-trees/{file}.md
  - 선택: {선택한 옵션}
  - 이유: {판단 기준 N번 → 현재 조건에 해당}
  - 대안: {검토했으나 선택하지 않은 옵션}
  ```

### Step 4: 적용
- 결정에 따라 구현 진행
- 구현 중 전제 조건이 달라지면 → Step 2로 돌아가 재판단

## 완료 조건
- decision-tree 기반 판단 근거가 context notes에 기록됨
- 선택과 대안이 명시됨
