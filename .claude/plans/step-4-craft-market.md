# Step 4: Craft Market + Quality

## Meta
- PRD 참조: Section 7, Step 4 (Week 8-10)
- 선행 조건: Step 3 완료
- 담당 Agent: backend, frontend, ai-service
- Workflow: feature-dev

## 목표
마켓 검색/필터링, AI 품질 분석, PGVector 유사 추천, 커뮤니티 리뷰/평점, 접근 제어, 신고 시스템을 구현한다. ai-service(FastAPI)의 첫 번째 실전 연동.

## Tasks

### 4.1 Market Domain
- [ ] 검색 포트 정의 (SearchSkillUseCase)
- [ ] 필터링/정렬 로직
- [ ] 검색 어댑터 (PostgreSQL FTS)
- [ ] PGVector 유사도 검색 어댑터

### 4.2 AI Quality Service
- [ ] FastAPI 품질 분석 엔드포인트
- [ ] Claude API 연동 (스킬 품질 점수 산출)
- [ ] PGVector 임베딩 생성/저장
- [ ] 유사 스킬 추천 로직
- [ ] 캐싱 (분석 결과, 임베딩)

### 4.3 Review Domain
- [ ] SkillReview 엔터티 (id, skillId, reviewerId, rating, comment)
- [ ] ReviewDomainService (평점 집계, 중복 리뷰 방지)
- [ ] ReviewController (`/api/v1/skills/{id}/reviews`)

### 4.4 Access Control + Report
- [ ] 유료 스킬 프리뷰 vs 전체 접근 제어
- [ ] SkillReport 엔터티 (신고 시스템)
- [ ] ReportController (`/api/v1/reports`)

### 4.5 Database
- [ ] Flyway V11: skill_reviews 테이블
- [ ] Flyway V12: skill_reports 테이블
- [ ] Flyway V13: skill_usage_logs 테이블
- [ ] Flyway V14: embeddings 관련 (PGVector)
- [ ] Flyway V15: 검색 인덱스 (FTS, GIN)

### 4.6 Frontend
- [ ] 마켓 메인 페이지
- [ ] 카테고리 브라우징
- [ ] 검색 결과 페이지 (필터, 정렬)
- [ ] 스킬 상세 페이지 (리뷰, 평점, 유사 추천)
- [ ] 리뷰 작성 UI
- [ ] 신고 UI

### 4.7 ErrorCode + i18n
- [ ] MarketErrorCode enum (MK0001~)
- [ ] ReviewErrorCode enum (RV0001~)
- [ ] AIErrorCode enum (AI0001~)
- [ ] messages.properties / messages_ko.properties 확장

## Harness 개선
- [ ] 기존 decision-trees 활용: search-infra-selection, search-relevance-tuning, pagination-strategy, cache-layer-design
- [ ] `docs/architecture/containers.md` 업데이트 (market, review, ai-service)
- [ ] ADR-0007: search-strategy
- [ ] ADR-0008: quality-scoring
- [ ] ADR-0009: caching-strategy
- [ ] `docs/api/guides/getting-started.md` (마켓 검색 API 튜토리얼)
- [ ] `docs/troubleshooting/ai-service.md` 실제 에러 추가
- [ ] `docs/guides/performance.md` (검색 p95 목표)

## 검증
- [ ] Unit: 검색 로직, 품질 점수 계산, 리뷰 집계, 접근 제어
- [ ] Integration: PGVector 유사 검색, FTS 한국어, AI 서비스 연동 (Testcontainers)
- [ ] E2E (첫 도입): 스킬 게시 → 마켓 검색 → 상세 보기 → 리뷰 작성
- [ ] 성능: 마켓 검색 API p95 < 200ms (k6)
- [ ] ai-service 에러 시 graceful degradation 확인
