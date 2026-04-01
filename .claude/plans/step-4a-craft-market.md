# Step 4a: Craft Market + Review

## Meta
- PRD 참조: Section 7, Step 4 (Week 8-9) — 전반부
- 선행 조건: Step 3 완료
- 담당 Agent: backend, frontend
- Workflow: feature-dev

## 목표
마켓 검색/필터링/정렬, 커뮤니티 리뷰/평점을 구현한다. ai-service 연동 없이 순수 Spring Boot + PostgreSQL로 마켓의 기본 기능을 완성한다.

## Tasks

### 4a.0 사전 결정
- [ ] ADR-0008: search-strategy — PostgreSQL FTS 적용 방식
  - pg_trgm extension 활용 (한국어 트라이그램 검색)
  - GIN 인덱스 전략
  - Phase 2에서 OpenSearch 전환 시 Port 인터페이스로 교체 가능하도록 설계

### 4a.1 Market Domain
- [ ] SearchSkillUseCase (검색 포트)
- [ ] 필터링 (카테고리, 태그, 라이선스, 정렬)
- [ ] SearchPort (Output Port) — 검색 엔진 추상화
- [ ] PgSearchAdapter — PostgreSQL FTS + pg_trgm
- [ ] Flyway V9: CREATE EXTENSION IF NOT EXISTS pg_trgm
- [ ] Flyway V10: FTS + GIN 인덱스 생성

### 4a.2 Review Domain
- [ ] SkillReview 엔터티 (id, skillId, reviewerId, rating 1-5, comment, createdAt)
- [ ] ReviewDomainService (평점 집계, 중복 리뷰 방지, 본인 스킬 리뷰 금지)
- [ ] CreateReviewUseCase, GetReviewsUseCase
- [ ] ReviewController (/api/v1/skills/{id}/reviews)
- [ ] Flyway V11: skill_reviews 테이블
- [ ] Flyway V12: skill_usage_logs 테이블 (VIEW/DOWNLOAD/FORK 추적)

### 4a.3 신고 시스템
- [ ] SkillReport 엔터티 (id, reporterId, skillId, reason, status)
- [ ] ReportController (/api/v1/reports)
- [ ] 신고 사유: DUPLICATE, COPYRIGHT, INAPPROPRIATE, OTHER
- [ ] 관리자 처리 상태: PENDING, REVIEWING, RESOLVED, DISMISSED

### 4a.4 Frontend
- [ ] 마켓 메인 페이지 (ISR 적용)
- [ ] 카테고리 브라우징 페이지
- [ ] 검색 결과 페이지 (필터, 정렬, 페이지네이션)
- [ ] 스킬 상세 페이지 (리뷰, 평점)
- [ ] 리뷰 작성/수정 UI
- [ ] 신고 UI (모달)

### 4a.5 ErrorCode + i18n
- [ ] MarketErrorCode (MK0001~)
- [ ] ReviewErrorCode (RV0001~)
- [ ] messages.properties / messages_ko.properties 확장

### 4a.6 E2E 테스트
- [ ] 스킬 게시 -> 마켓 검색 -> 상세 보기 -> 리뷰 작성 (Playwright)

## 검증
- [ ] Unit: 검색 로직, 리뷰 집계, 중복 리뷰 방지
- [ ] Integration: FTS 검색 (Testcontainers), 리뷰 CRUD
- [ ] E2E: 스킬 게시 -> 마켓 검색 -> 상세 -> 리뷰 작성
- [ ] 검색 API 응답 시간 측정 (기준선 확보, p95 < 500ms 목표)
