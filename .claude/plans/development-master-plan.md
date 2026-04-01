# AI Craft Hub - 체계적 개발을 위한 마스터 플랜 수립

## Context

PRD(`ai-craft-hub-prd.md`)가 완성되었으나 코드는 아직 없는 Stage 0 상태. PRD의 Phase 1 MVP(12주, 5 Step)를 **한 번에 작업하지 않고** 세부 plan으로 분해하되, 각 단계마다 harness 개선(문서화, troubleshooting, 코드 품질)을 함께 진행하여 체계적 개발 환경을 점진적으로 구축한다.

**이 plan의 산출물**: master-plan.md + 6개 세부 plan + PRD 참조 경로 추가

---

## 전체 구조

```
.claude/plans/
├── ai-craft-hub-prd.md          # PRD (기존, 참조 경로 추가)
├── master-plan.md               # 마스터 플랜 (신규)
├── step-0-foundation.md         # Cross-cutting 기반 수립 (신규)
├── step-1-bootstrap.md          # 프로젝트 부트스트래핑 (신규)
├── step-2-auth.md               # 인증 + 사용자 프로필 (신규)
├── step-3-craft-builder.md      # Craft Builder 핵심 (신규)
├── step-4-craft-market.md       # Craft Market + 품질 검증 (신규)
└── step-5-integration.md        # 통합 + 배포 (신규)

docs/                            # 프로젝트 문서 (신규 디렉토리)
├── templates/                   # 문서 템플릿 (MADR, SRE runbook)
├── architecture/
│   ├── decisions/               # ADR (MADR Bare Minimal)
│   ├── context.md               # C4 Context Diagram (Mermaid)
│   └── containers.md            # C4 Container Diagram (Mermaid)
├── api/
│   ├── response-standards.md    # Stripe-inspired + RFC 9457
│   └── guides/                  # Getting Started, Auth, Errors
├── troubleshooting/             # 에러 해결 가이드 (SRE 5섹션)
├── guides/                      # 개발/배포 가이드
└── runbooks/                    # 운영 런북 (PagerDuty 간소화)

.github/
└── PULL_REQUEST_TEMPLATE.md     # PR 체크리스트 (신규)
```

---

## 단계 1: master-plan.md 생성

### 파일: `.claude/plans/master-plan.md`

**내용 구조**:
- Overview: PRD 참조, 현재 Phase/Stage
- Progress Tracker: 6개 Step 상태 테이블 (plan/session/context 경로 포함)
- Cross-Cutting Concerns 추적 매트릭스: 문서화, 코드 품질, 테스트, CI/CD, API 표준, DB Migration, Error Handling, Troubleshooting → 각 Step별 무엇을 하는지 매핑
- Harness Evolution Tracker: 각 Step별 harness 변경 사항
- Step 간 의존성: Step 0→1→2→3→4→5 순차

### 핵심 테이블

| Step | Plan 파일 | PRD 대응 | 핵심 내용 |
|------|-----------|----------|-----------|
| 0 | step-0-foundation.md | (PRD 이전) | 문서 템플릿, 품질 규칙, troubleshooting 체계, 표준 정의 |
| 1 | step-1-bootstrap.md | Step 1 (Week 1-2) | Turborepo, Spring Boot, Next.js, Docker, CI |
| 2 | step-2-auth.md | Step 2 (Week 3-4) | OAuth2, JWT, 프로필, Spring Security 7 |
| 3 | step-3-craft-builder.md | Step 3 (Week 5-7) | Skill 도메인, 버전관리, 에디터, SKILL.md |
| 4 | step-4-craft-market.md | Step 4 (Week 8-10) | 검색, AI 품질, 리뷰, 접근제어 |
| 5 | step-5-integration.md | Step 5 (Week 11-12) | 알림, 성능, 배포, E2E, 시드 |

---

## 단계 2: step-0-foundation.md 생성

Step 0은 코드 작성 전에 모든 cross-cutting concerns의 기준을 수립한다.

### 2.1 문서 템플릿 생성 (`docs/templates/`)

리서치 + portal-universe 실적 기반 포맷 채택:

| 템플릿 | 포맷 기반 | 핵심 섹션 |
|--------|-----------|-----------|
| `adr.md` | **portal-universe ADR 포맷** (58개 실적) | Context → Decision → Alternatives(표) → Rationale → Trade-offs(✅/⚠️) → Implementation → References → 변경이력 |
| `troubleshooting-entry.md` | **Google SRE/PagerDuty 기반** (Emmer 5섹션) | Summary → Triage & Severity → Mitigation → Validation → Remediation |
| `runbook.md` | **PagerDuty IR 간소화** | Summary → Triage → Steps → Rollback → Monitoring |

**참고**: portal-universe ADR 템플릿 위치 → `portal-universe/docs/templates/adr-template.md`

**제거한 템플릿**:
- `api-endpoint.md` → SpringDoc OpenAPI 자동 생성으로 대체
- `module-guide.md` → C4 Container Diagram(Mermaid) + ADR 조합으로 대체

### 2.2 API 응답 표준 (`docs/api/response-standards.md`)

**portal-universe 스타일 통일** 채택. 기존 프로젝트에서 검증된 패턴을 재사용하되, 다중 프레임워크(Spring Boot + FastAPI + Next.js + Expo) 일관성을 최우선으로 한다.

**선택 근거**: RFC 9457 ProblemDetail은 Spring Boot 4에서 네이티브 지원되지만, FastAPI에서는 직접 구현 필요. 모든 서비스에서 동일한 응답 구조를 사용하면 프론트엔드 파싱 로직이 하나로 통일되어 개발 효율이 높다. 공식 표준보다 **다중 서비스 일관성**이 이 프로젝트에서 더 중요.

**참고**: portal-universe 구현 → `services/common-library/src/main/java/.../response/`

**단건 응답** — `ApiResponse<T>`:
```json
{
  "success": true,
  "data": {
    "id": "skill_abc",
    "title": "GPT Prompt Kit",
    "license": "FREE_OPEN",
    "creator": { "id": "user_xyz", "name": "Expert Kim" }
  }
}
```

**리스트 응답** — `ApiResponse<PageResponse<T>>`:
```json
{
  "success": true,
  "data": {
    "items": [
      { "id": "skill_abc", "title": "GPT Prompt Kit", ... }
    ],
    "page": 1,
    "size": 20,
    "totalElements": 150,
    "totalPages": 8
  }
}
```

**에러 응답** — `ApiResponse<null>` + `ErrorResponse`:
```json
{
  "success": false,
  "error": {
    "code": "CR0001",
    "message": "Skill with id abc not found",
    "timestamp": "2026-03-31T09:00:00+09:00",
    "path": "/api/v1/skills/abc",
    "details": [
      { "field": "title", "message": "must not be blank", "rejectedValue": "" }
    ]
  }
}
```
- `message`는 `Accept-Language` 헤더에 따라 다국어 반환
- `code`는 항상 `{2문자}{4숫자}` 포맷 (클라이언트에서 코드 기반 분기 가능)

**전 서비스 통일 구현**:
- Spring Boot (Kotlin): `ApiResponse<T>`, `ErrorResponse`, `PageResponse<T>`, `GlobalExceptionHandler`
- FastAPI (Python): `ApiResponse[T]` (Pydantic Generic), `ErrorResponse`, `PageResponse[T]`
- Next.js/Expo (TypeScript): `ApiResponse<T>`, `ErrorResponse`, `PageResponse<T>` 타입 정의 (`packages/shared`)
- `@JsonInclude(NON_NULL)`: null 필드 JSON 제외
- PageResponse: 1-based 페이지 번호 (Spring 0-based → 1-based 변환)
- ErrorCode: 인터페이스 정의 → 서비스별 Enum 구현 (예: `CRAFT_NOT_FOUND`, `AUTH_TOKEN_EXPIRED`)
- HTTP Status Code: 200/400/401/403/404/409/422/500

### 2.2.1 API 컨벤션 (`docs/api/response-standards.md`에 포함)

**API 버전 관리** (portal-universe 부분 적용 → AI Craft Hub 처음부터 통일):
- URI: `/api/v1/{resource}` — 모든 서비스 통일
- 응답에 `version` 필드 추가 검토 (velog 문서 참고: detail version `1.0.0.5`)
- Breaking change 시 `/api/v2/` 새 경로 + 구버전 병행 운영

**URL 설계 규칙** (velog 문서 기반):
- 영소문자 + dash(`-`) + 숫자만 사용 (underscore, 대문자 금지)
- 명사만 사용 (동사 금지): `/skills` (O), `/get-skills` (X)
- 컬렉션: 복수형, 단일: 단수형
- HTTP 메서드: GET/POST/PUT/DELETE (PATCH 미사용)

**데이터 타입 규칙** (velog 문서 기반):
- Boolean: `true`/`false` (문자열 "Y"/"N" 금지)
- 숫자: JSON number 타입 (문자열 금지)
- 날짜/시간: ISO-8601 + 타임존 필수 (`2026-03-31T09:00:00+09:00`)
- 통화: 최소 단위 숫자 (`{ "amount": 1500 }`)
- 빈 리스트: `[]` (null 금지)
- Null: `@JsonInclude(NON_NULL)` 적용, null vs {} vs [] 구분

### 2.3 코드 품질 규칙 (`rules/code-quality.md` 신규)

| 영역 | 규칙 |
|------|------|
| Backend (Kotlin) | ktlint + detekt, Public API에 KDoc 필수, 테스트 커버리지 Domain 90%/App 80%/Adapter 60% |
| Frontend (TS) | ESLint + Prettier + Tailwind sort, Exported functions에 JSDoc 필수 |
| AI Service (Python) | ruff + mypy strict, Google style docstring |
| 공통 | 테스트 메서드명 `should X when Y`, AAA 패턴, Fixture/Factory로 테스트 데이터 관리 |

### 2.4 Troubleshooting 체계

**구조**:
```
docs/troubleshooting/
├── index.md          # 증상 키워드 → 가이드/항목ID 역방향 인덱스
├── spring-boot.md    # 초기 시드: connection pool, @Transactional, circular dep, OSIV
├── nextjs.md         # 초기 시드: hydration mismatch, RSC boundary, middleware loop
├── docker.md         # 초기 시드: port conflict, volume permission, cache invalidation
├── database.md       # 초기 시드: Flyway checksum, PGVector setup, index missing
├── auth.md           # 초기 시드: OAuth redirect URI, JWT expiry, CORS preflight
└── ai-service.md     # 초기 시드: rate limit, embedding dimension, async timeout
```

**에러 기록 포맷** (행동 중심 5섹션):
```markdown
### [TS-NNNN] {에러 제목}
#### Summary
{무슨 일이 일어나는지 plain language. 관련 로그/메트릭 링크}
#### Triage & Severity
{영향 범위, 심각도 판단 기준, 발생 빈도}
#### Mitigation (즉시 조치)
1. {실행할 명령어/수정 내용}
2. Verify: {확인 방법}
#### Validation
{시스템 정상 확인 방법: 메트릭, 로그, health check}
#### Remediation (영구 수정)
{임시 조치 → 영구 수정 전환. 예방 조치. 관련 문서/ADR 링크}
Tags: #spring-boot #connection-pool
```

**rules/core.md 확장**: Problem Solving 절차에 2단계 "기존 지식 검색 (troubleshooting index)" + 5단계 "해결 후 기록" 추가

### 2.5 DB Migration 컨벤션

- Flyway 파일명: `V{yyyyMMdd_HHmm}__{description}.sql`
- 한 파일에 한 가지 변경만
- 기존 migration 파일 수정 금지
- Rollback SQL도 함께 작성

### 2.6 Error Handling 패턴

portal-universe의 `ErrorCode` 인터페이스 + `CustomBusinessException` + `GlobalExceptionHandler` 패턴 재사용.

| 레이어 | 패턴 | 구현 |
|--------|------|------|
| Domain | Domain Exception | `CustomBusinessException(ErrorCode)` — ErrorCode Enum으로 코드/메시지/HTTP status 정의 |
| Application | UseCase에서 Domain Exception 전파 | catch하지 않고 상위로 |
| Adapter (Controller) | `@RestControllerAdvice` GlobalExceptionHandler | Domain Exception → `ApiResponse.error()` 자동 변환 |
| Frontend | TanStack Query onError | `if (!response.success) handleError(response.error)` — 모든 서비스 동일 로직 |
| AI Service | FastAPI exception_handler | 동일한 `ApiResponse` 구조로 에러 반환 |

**ErrorCode 체계** (portal-universe 개선: 2문자 + 4숫자 통일 + 다국어):
- 포맷: `{2-letter prefix}{4-digit number}` — 예: `CM0001`, `CR0001`
- 공통: `CM0001`~`CM9999` (INTERNAL_SERVER_ERROR, INVALID_INPUT, NOT_FOUND, ...)
- Auth: `AU0001`~`AU9999` (TOKEN_EXPIRED, INVALID_CREDENTIALS, ...)
- Craft: `CR0001`~`CR9999` (SKILL_NOT_FOUND, INVALID_SKILL_STATE, ...)
- Market: `MK0001`~`MK9999` (SEARCH_FAILED, REVIEW_NOT_ALLOWED, ...)
- Review: `RV0001`~`RV9999`
- AI: `AI0001`~`AI9999` (ANALYSIS_FAILED, LLM_TIMEOUT, ...)

**다국어 지원 (i18n)**:
- ErrorCode Enum에는 **코드와 HTTP status만** 정의 (메시지 하드코딩 금지)
- 메시지는 Spring `MessageSource`로 외부화:
  - `messages.properties` (기본, 영어)
  - `messages_ko.properties` (한국어)
- 에러 메시지 키: `error.{code}` (예: `error.CR0001=Skill not found`)
- `Accept-Language` 헤더로 언어 결정
- FastAPI: gettext 또는 JSON 기반 메시지 파일로 동일 구조
- 프론트엔드: `packages/shared`에 에러 코드 → 메시지 매핑 (next-intl 또는 i18next)

### 2.7 PR Template (`.github/PULL_REQUEST_TEMPLATE.md`)

**What/Why/How + 체크리스트 5개 이하** (리서치: 7개 이상이면 무시됨):

```markdown
## What
{변경사항 1-2줄 요약}

## Why
{이 변경이 필요한 이유. 관련 이슈: #xxx}

## How
{구현 접근 방식. 핵심 결정}

## Checklist
- [ ] 테스트 추가/수정됨
- [ ] Hexagonal 의존성 방향 준수 (Domain에 프레임워크 어노테이션 없음)
- [ ] API 변경 시 하위 호환성 확인
- [ ] DB 변경 시 Flyway 마이그레이션 포함
- [ ] 새 에러 패턴 발견 시 troubleshooting 항목 추가
```

### 2.8 Workflow 업데이트

- `feature-dev.md`: Step 1에 "API spec 초안 작성", Step 4에 "문서 업데이트 확인" 추가
- `bug-fix.md`: 완료 조건에 "troubleshooting 항목 추가 (새 에러 패턴인 경우)" 명시

### 2.9 rules/core.md 확장

Problem Solving에 troubleshooting 검색(2단계) + 해결 후 기록(5단계) 추가

---

## 단계 3: step-1-bootstrap.md 생성

**PRD 대응**: Section 7, Step 1 (Week 1-2)
**담당 Agent**: backend, frontend, ai-service, infra

### Tasks
1. Turborepo 모노레포 초기화 (apps/web, apps/mobile, packages/shared, packages/ui, packages/config)
2. Spring Boot 4.0.x + Kotlin 2.2 + Java 25 프로젝트 (Hexagonal 디렉토리 구조)
3. Next.js 16 App Router 프로젝트
4. Expo SDK 55 기본 셋업
5. FastAPI + Python 3.13 프로젝트
6. Docker Compose (PostgreSQL 18 + PGVector + Redis 8 + MinIO + MailHog)
7. GitHub Actions CI 파이프라인 (lint + test + build)
8. Terraform 기본 구조 (infra/)
9. Linter 설정 적용 (ktlint, detekt, ESLint, Prettier, ruff, mypy)
10. 테스트 프레임워크 설정 (JUnit 5 + MockK, Vitest, pytest)

### Harness 개선
- `settings.json`: detekt, ruff 명령 permissions 추가
- `CLAUDE.md` Verification: detekt, ruff 검증 명령 추가
- agents/ 각 파일에 실제 디렉토리 경로 반영
- `docs/architecture/context.md` 작성 (C4 Context Diagram, Mermaid)
- `docs/architecture/containers.md` 작성 (C4 Container Diagram, Mermaid)
- `docs/guides/getting-started.md` 작성
- ADR 3건 (portal-universe 포맷): 0001-hexagonal-architecture, 0002-turborepo-monorepo, 0003-expo-react-native
- SpringDoc OpenAPI 설정 (자동 API spec 생성)
- API 버전 관리: 모든 컨트롤러 `/api/v1/` prefix 적용
- portal-universe common-library 패턴 이식: ApiResponse, ErrorResponse, PageResponse, ErrorCode 인터페이스

### 검증
- `docker compose up -d` → 모든 컨테이너 healthy
- `cd server && ./gradlew build` 성공
- `cd apps/web && npm run build` 성공
- GitHub Actions CI 녹색

---

## 단계 4: step-2-auth.md 생성

**PRD 대응**: Section 7, Step 2 (Week 3-4)
**담당 Agent**: backend, frontend

### Tasks
1. User 도메인 모델 (Domain Layer)
2. Auth 포트 정의 (RegisterUseCase, LoginUseCase, RefreshTokenUseCase)
3. Spring Security 7 + JWT + OAuth2 어댑터
4. Kakao/Google OAuth2 연동
5. 이메일 회원가입
6. JWT 발급/갱신/만료
7. User Profile CRUD
8. Flyway V1~V3 (users, refresh_tokens, user_profiles)
9. Next.js 로그인/회원가입/프로필 페이지
10. packages/shared에 auth API 타입

### Harness 개선
- `docs/architecture/containers.md` 업데이트 (auth 모듈 추가)
- ADR: 0004-jwt-oauth2-strategy (MADR Bare Minimal)
- `docs/api/guides/authentication.md` 작성 (OAuth2 흐름, JWT 사용법)
- `docs/troubleshooting/auth.md` 실제 에러 추가

### 검증
- Unit: Domain Service, JWT 생성/검증
- Integration: OAuth2 (mock provider), DB CRUD (Testcontainers)
- 수동: 소셜 로그인 → 프로필 수정 → 로그아웃 → 재로그인

---

## 단계 5: step-3-craft-builder.md 생성

**PRD 대응**: Section 7, Step 3 (Week 5-7)
**담당 Agent**: backend, frontend

### Tasks
1. Skill 도메인 모델 (Skill, SkillVersion, SkillComponent, QualityScore)
2. Harness 도메인 모델
3. Skill CRUD 포트/유즈케이스
4. 버전 관리 로직 (Domain Service)
5. 도메인별 템플릿 시스템 (5-10개)
6. 구조화된 프롬프트 편집기 UI
7. SKILL.md import/export
8. 스킬 컴포넌트 관리
9. 라이선스 선택 시스템
10. Flyway V4~V10
11. Category 도메인 + 시드 데이터

### Harness 개선
- `docs/architecture/containers.md` 업데이트 (craft 모듈 추가)
- ADR: 0005-skill-md-format, 0006-version-control-strategy (MADR Bare Minimal)
- `docs/api/guides/errors.md` 작성 (에러 코드 목록, ProblemDetail 사용 가이드)
- `docs/troubleshooting/` skill 관련 문서 추가

### 검증
- Unit: 버전 관리 규칙, 라이선스 검증, QualityValidationService
- Integration: Skill CRUD API, SKILL.md 파싱/생성
- 수동: 로그인 → 스킬 생성(편집기) → 버전 저장 → SKILL.md 내보내기/가져오기

---

## 단계 6: step-4-craft-market.md 생성

**PRD 대응**: Section 7, Step 4 (Week 8-10)
**담당 Agent**: backend, frontend, ai-service

### Tasks
1. Market 도메인 모델 (검색, 필터링, 정렬)
2. 검색 어댑터 (PostgreSQL FTS + PGVector 유사도)
3. AI 품질 분석 서비스 (FastAPI + Claude API)
4. PGVector 임베딩 생성/저장/유사검색
5. 커뮤니티 리뷰/평점 시스템
6. 유료 스킬 접근 제어 (프리뷰 vs 전체)
7. 불법 공유 신고 시스템
8. 마켓 메인/카테고리/검색 UI
9. 스킬 상세 페이지
10. Flyway V11~V15

### Harness 개선
- 기존 decision-trees 활용: search-infra-selection, search-relevance-tuning, pagination-strategy, cache-layer-design
- `docs/architecture/containers.md` 업데이트 (market, review, ai-service 모듈)
- ADR: 0007-search-strategy, 0008-quality-scoring, 0009-caching-strategy (MADR Bare Minimal)
- `docs/api/guides/getting-started.md` 작성 (마켓 검색 API 중심 튜토리얼)
- `docs/troubleshooting/ai-service.md` 실제 에러 추가
- `docs/guides/performance.md` 작성 (검색 p95 목표)

### 검증
- Unit: 검색 로직, 품질 점수, 리뷰 집계
- Integration: PGVector 유사 검색, FTS 한국어, AI 서비스
- E2E (첫 도입): 스킬 게시 → 검색 → 상세 → 리뷰
- 성능: 마켓 검색 API p95 < 200ms (k6)

---

## 단계 7: step-5-integration.md 생성

**PRD 대응**: Section 7, Step 5 (Week 11-12)
**담당 Agent**: backend, frontend, infra

### Tasks
1. 알림 시스템 (이메일 + 인앱)
2. 반응형 웹 최적화
3. 성능 최적화 (Redis 캐싱, 이미지, API 응답)
4. Staging K8s 배포
5. Production AWS 배포 (Terraform + ECS Fargate)
6. 랜딩 페이지 + 온보딩 플로우
7. 시드 스킬 20-30개
8. Playwright E2E 전체 스위트
9. k6 부하 테스트
10. 보안 점검
11. CloudWatch 모니터링/로깅
12. 최종 문서 정리

### Harness 개선
- `workflows/deploy.md` 신규 (배포 워크플로우)
- `rules/deployment.md` 신규 (배포 전 체크리스트)
- `docs/guides/deployment.md`, `docs/guides/monitoring.md` 작성
- ADR: 0010-deployment-strategy
- `docs/runbooks/` 운영 런북 (재시작, 롤백, DB migration)
- `docs/troubleshooting/index.md` 종합 색인 완성
- CI/CD: E2E 테스트 + staging 자동배포 + prod 수동승인

### 검증
- E2E: 가입 → 스킬 생성 → 마켓 공유 → 검색 → 리뷰 (전체 플로우)
- 성능: k6 p95 < 200ms
- 보안: 접근 제어 침투 테스트
- 인프라: Local → Staging → Production 파이프라인

---

## 단계 8: PRD 참조 경로 추가

`ai-craft-hub-prd.md` Section 7의 각 Step에 다음을 추가:

```markdown
#### Step N. {Title} (Week X-Y)
- **계획 상세**: `.claude/plans/step-{N}-{name}.md`
- **진행 추적**: `.claude/sessions/step-{N}-{name}.md`
- **결정 기록**: `.claude/contexts/step-{N}-{name}.md`
```

---

## Cross-Cutting Concerns 배분 매트릭스

| Concern | Step 0 | Step 1 | Step 2 | Step 3 | Step 4 | Step 5 |
|---------|--------|--------|--------|--------|--------|--------|
| 문서 템플릿 | **생성** | 적용 | 적용 | 적용 | 적용 | 최종 검증 |
| 코드 품질 | **규칙 정의** | Lint 설정 | 첫 적용 | 누적 검증 | 누적 검증 | 전체 감사 |
| 테스트 전략 | **정의** | 프레임워크 설정 | Unit+Integ | Unit+Integ | +E2E+성능 | E2E 전체 |
| CI/CD | **구조 정의** | 기본 파이프라인 | 확장 | 확장 | 확장 | **완성** |
| API 표준 | **포맷 정의** | 공통 래퍼 | auth API | craft API | market API | 전체 검증 |
| DB Migration | **컨벤션 정의** | Flyway 설정 | V1~V3 | V4~V10 | V11~V15 | 최종 정리 |
| Error Handling | **패턴 정의** | 공통 핸들러 | auth 에러 | craft 에러 | market/AI 에러 | 전체 검증 |
| Troubleshooting | **템플릿+시드** | - | auth 실전 | skill 실전 | search/AI 실전 | **종합 색인** |

---

## 수정 대상 기존 파일

| 파일 | 변경 내용 |
|------|-----------|
| `.claude/rules/core.md` | Problem Solving 2단계(troubleshooting 검색) + 5단계(해결 후 기록) 추가 |
| `.claude/workflows/feature-dev.md` | Step 1에 API spec 초안, Step 4에 문서 업데이트 확인 추가 |
| `.claude/workflows/bug-fix.md` | 완료 조건에 troubleshooting 항목 추가 명시 |
| `.claude/plans/ai-craft-hub-prd.md` | Section 7 각 Step에 세부 plan/session/context 경로 추가 |

## 신규 생성 파일

| 파일 | 생성 단계 |
|------|-----------|
| `.claude/plans/master-plan.md` | 단계 1 |
| `.claude/plans/step-0-foundation.md` | 단계 2 |
| `.claude/plans/step-1-bootstrap.md` | 단계 3 |
| `.claude/plans/step-2-auth.md` | 단계 4 |
| `.claude/plans/step-3-craft-builder.md` | 단계 5 |
| `.claude/plans/step-4-craft-market.md` | 단계 6 |
| `.claude/plans/step-5-integration.md` | 단계 7 |
| `.claude/rules/code-quality.md` | Step 0 |
| `docs/templates/*.md` (3개: adr, troubleshooting, runbook) — ADR는 portal-universe 포맷 | Step 0 |
| `docs/api/response-standards.md` (portal-universe 스타일 + API 컨벤션 + 데이터 타입 규칙) | Step 0 |
| `docs/troubleshooting/*.md` (7개: index + 6 기술별) | Step 0 |
| `.github/PULL_REQUEST_TEMPLATE.md` (What/Why/How + 5 checklist) | Step 0 |

---

## Verification

1. 모든 plan 파일 생성 후 `auto-session-context.sh` 훅에 의해 session/context 자동 생성 확인
2. master-plan.md에서 모든 세부 plan 참조 경로가 유효한지 확인
3. PRD의 참조 경로가 실제 파일과 일치하는지 확인
4. 기존 rules/workflows 수정 시 기존 기능 손상 없는지 확인
5. Step 0의 문서 템플릿이 일관된 포맷인지 확인

## 실행 순서

0. **이 메타 plan을 프로젝트로 이동**: `~/.claude/plans/tranquil-booping-wozniak.md` → `ai-craft-hub/.claude/plans/` (이름 변경: `development-master-plan.md`)
1. master-plan.md 생성 (프로젝트 내부)
2. step-0~5 plan 파일 6개 순차 생성 (session/context 자동 생성됨)
3. PRD에 참조 경로 추가
4. 기존 파일 수정 (rules/core.md, workflows 2개)
5. Step 0 즉시 실행: docs/ 구조 + 템플릿 + 규칙 파일 생성
