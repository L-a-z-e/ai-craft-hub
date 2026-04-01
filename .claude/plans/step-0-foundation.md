# Step 0: Foundation (Cross-Cutting 기반 수립)

## Meta
- PRD 참조: PRD 이전 단계 (코드 작성 전 기반 수립)
- 선행 조건: 없음
- 담당 Agent: 메인 에이전트
- Workflow: 해당 없음 (harness 정비)

## 목표
코드 작성 전에 문서 템플릿, API 응답 표준, 코드 품질 규칙, troubleshooting 체계, review 프로세스, harness 관리 체계 등 모든 cross-cutting concerns의 기준을 수립한다. "문서를 위한 문서"가 아닌 **개발 중 실제로 참조하고 업데이트하는** 실용적 체계를 만든다.

## Tasks

### 0.1 문서 템플릿 생성

**원칙**: 각 문서는 "언제, 왜 열어보는가"에 답하는 실용적 포맷.

- [ ] `docs/templates/adr.md` — 경량화 5섹션
  - Context (왜 결정이 필요한가)
  - Decision (무엇을 결정했는가)
  - Alternatives (다른 건 왜 안됐는가 — 표 형식: 옵션/장점/단점)
  - Rationale (왜 이 결정인가)
  - Trade-offs (✅ 얻는 것 / ⚠️ 잃는 것)
  - Implementation, References, 변경이력 등은 **필요 시에만** 추가 (빈 섹션 금지)

- [ ] `docs/templates/troubleshooting-entry.md` — SRE 행동 중심 5섹션
  - Summary (무슨 일이 일어나는가 — plain language)
  - Triage & Severity (영향 범위, 심각도, 발생 빈도)
  - Mitigation (즉시 실행할 명령어 + 확인 방법)
  - Validation (시스템 정상 확인 방법)
  - Remediation (영구 수정 + 예방 조치)

- [ ] `docs/templates/runbook.md` — SRE 5섹션 (실행 가능한 체크리스트)
  - Summary (트리거 조건 + 대시보드/SLO 링크)
  - Triage (심각도 판단 기준)
  - Mitigation (실행할 명령어 순서 + 각 단계 확인)
  - Validation (정상 복구 확인)
  - Remediation (후속 조치)

### 0.2 API 응답 표준 문서 (통과)
- [ ] `docs/api/response-standards.md` 작성
  - 성공: ApiResponse<T> `{ success, data }` (portal-universe 스타일)
  - 에러: ErrorResponse `{ code, message, timestamp, path, details[] }` (2문자+4숫자 코드, i18n)
  - 페이지네이션: PageResponse<T> `{ items, page, size, totalElements, totalPages }` (1-based)
  - API 버전 관리: `/api/v1/` URI 규칙
  - URL 설계: 영소문자+dash, 명사, 복수형
  - 데이터 타입: Boolean/숫자(JSON number)/날짜(ISO-8601+TZ)/통화(최소단위)/null
  - HTTP 메서드: GET/POST/PUT/DELETE (PATCH 미사용)

### 0.3 코드 품질 규칙 (구체화)

- [ ] `.claude/rules/code-quality.md` 작성 — portal-universe 실적 기반 + AI Craft Hub 확장

**Backend (Kotlin/Spring Boot 4)**:
- ktlint: Kotlin Official Style Guide + max line 120 + trailing comma
- detekt: complexity, naming, style 규칙
- KDoc: Public class/method에 필수, private은 코드로 의도 표현
- JaCoCo 커버리지: 전체 60%, Domain Service 90%, Application Service 80%, Controller 70%, Repository 0% (JPA 자동)
- 커버리지 제외: config/, dto/, entity/, exception/, *Application*, *Config*, *Request*, *Response*
- 테스트: `@Nested` + `@DisplayName("should_{결과}_when_{조건}")`, AAA(given-when-then) 패턴

**Frontend (TypeScript/Next.js 16)**:
- ESLint: `@typescript-eslint/recommended` + `react-hooks/recommended`
- `no-unused-vars`: error (`_` prefix 허용)
- `--max-warnings 0`: CI에서 경고도 실패 처리
- Prettier: 2 spaces, single quotes, trailing commas, `prettier-plugin-tailwindcss`
- JSDoc: Exported function/component에 필수, Props interface에 설명
- Vitest: 유틸 80%+, 컴포넌트 50%+

**AI Service (Python 3.13/FastAPI)**:
- ruff: target py313, line-length 120, select E/F/I/W/UP/S/B
- mypy: strict mode + Pydantic plugin
- Docstring: Google style, Public function에 필수 (Args/Returns/Raises)
- pytest: 커버리지 70%+

### 0.4 Troubleshooting 체계 (디렉토리 기반)

**구조**: 기술별 디렉토리 + 에러별 개별 파일 + 레벨별 인덱스

```
docs/troubleshooting/
├── index.md                              # 마스터 인덱스 (전체 증상 키워드 검색)
├── spring-boot/
│   ├── index.md                          # Spring Boot 인덱스
│   ├── TS-SB-0001-connection-pool-exhaustion.md   # 초기 시드
│   ├── TS-SB-0002-transactional-scope.md
│   ├── TS-SB-0003-circular-dependency.md
│   └── TS-SB-0004-osiv-pitfall.md
├── nextjs/
│   ├── index.md
│   ├── TS-NJ-0001-hydration-mismatch.md
│   ├── TS-NJ-0002-rsc-client-boundary.md
│   └── TS-NJ-0003-middleware-redirect-loop.md
├── docker/
│   ├── index.md
│   ├── TS-DK-0001-port-conflict.md
│   ├── TS-DK-0002-volume-permission.md
│   └── TS-DK-0003-build-cache-invalidation.md
├── database/
│   ├── index.md
│   ├── TS-DB-0001-flyway-checksum-mismatch.md
│   ├── TS-DB-0002-pgvector-extension-setup.md
│   └── TS-DB-0003-missing-index.md
├── auth/
│   ├── index.md
│   ├── TS-AU-0001-oauth-redirect-uri-mismatch.md
│   ├── TS-AU-0002-jwt-expiry-handling.md
│   └── TS-AU-0003-cors-preflight.md
└── ai-service/
    ├── index.md
    ├── TS-AI-0001-claude-api-rate-limit.md
    ├── TS-AI-0002-embedding-dimension-mismatch.md
    └── TS-AI-0003-async-timeout.md
```

- [ ] 마스터 인덱스 (`index.md`) — 증상 키워드 → 기술/항목ID 매핑 테이블
- [ ] 기술별 디렉토리 6개 (spring-boot, nextjs, docker, database, auth, ai-service)
- [ ] 기술별 인덱스 (`{tech}/index.md`) — 해당 기술 에러 목록 + 빈도/심각도
- [ ] 초기 시드: 기술별 3-4개 (총 ~20개) — SRE 5섹션 포맷
- [ ] 에러 코드: `TS-{기술코드 2자}-{4숫자}` (예: TS-SB-0001)

### 0.5 PR Template + Review 프로세스

- [ ] `.github/PULL_REQUEST_TEMPLATE.md` — What/Why/How + 체크리스트 5개

- [ ] `docs/guides/review-process.md` — PR 전 셀프 리뷰 + 코드 리뷰 가이드
  - **셀프 리뷰 체크리스트** (PR 생성 전 필수):
    - 가독성: 네이밍 명확, 메서드 50줄 이내, 중첩 3단계 이내
    - Hexagonal: Domain에 프레임워크 어노테이션 없음, Port가 Application에 위치
    - 성능: N+1 쿼리 없음, 인덱스 확인, 페이징 처리
    - 보안: SQL Injection, XSS, CSRF 확인
    - 테스트: 새 코드에 대한 테스트 존재, edge case 커버
  - **AI 리뷰 지침** (Claude Code reviewer agent 활용):
    - Conventional Comments 라벨 사용 (praise/suggestion/issue/nitpick/question)
    - blocking vs non-blocking 구분
    - 아키텍처 위반(Hexagonal)은 항상 blocking

### 0.6 Harness 관리 체계 + harness-evolve 스킬 개선

#### 0.6.1 `.claude/harness/` 관리 디렉토리 생성
- [ ] `manifest.md` — 전체 구성요소 등록부 (agents, workflows, rules, hooks, decision-trees, docs 목록 + 목적/상태/추가일)
- [ ] `changelog.md` — 변경 이력 (날짜/변경/이유, Added/Modified/Removed)
- [ ] `health.md` — P1-P9 건강 점수 + 진단 이력 (harness-evolve가 업데이트)

#### 0.6.2 harness-evolve 스킬 개선
- [ ] `~/.claude/skills/harness-evolve/SKILL.md` 수정:
  - Step 1 진단 결과를 `{project}/.claude/harness/health.md`에 자동 기록
  - Step 4 GC 결과를 `{project}/.claude/harness/changelog.md`에 자동 추가
  - Step 5 적용된 변경사항을 `{project}/.claude/harness/changelog.md`에 자동 추가
  - `manifest.md` 자동 갱신 (구성요소 추가/제거 시)

#### 0.6.3 기존 Harness 파일 수정
- [ ] `rules/core.md` — Problem Solving 5단계 확장 (이미 완료, 검증만)
- [ ] `workflows/feature-dev.md` — API spec 초안 + 문서 업데이트 확인 (이미 완료, 검증만)
- [ ] `workflows/bug-fix.md` — troubleshooting 기록 완료 조건 (이미 완료, 검증만)

## 산출물

| 카테고리 | 파일 | 수량 |
|----------|------|------|
| 문서 템플릿 | `docs/templates/` (adr, troubleshooting, runbook) | 3 |
| API 표준 | `docs/api/response-standards.md` | 1 |
| 코드 품질 | `.claude/rules/code-quality.md` | 1 |
| Troubleshooting | `docs/troubleshooting/` (마스터 인덱스 + 6 디렉토리 × (인덱스 + 시드 3-4개)) | ~27 |
| PR + Review | `.github/PULL_REQUEST_TEMPLATE.md` + `docs/guides/review-process.md` | 2 |
| Harness 관리 | `.claude/harness/` (manifest, changelog, health) | 3 |
| 스킬 개선 | `~/.claude/skills/harness-evolve/SKILL.md` 수정 | 1 (수정) |
| 기존 파일 수정 | rules/core.md, workflows 2개 (검증) | 3 (검증) |

## 검증
- [ ] ADR 템플릿으로 실제 ADR 1건 작성 테스트 (0001-hexagonal-architecture를 Step 1에서 사용)
- [ ] Troubleshooting 시드 항목이 SRE 5섹션 포맷 준수
- [ ] response-standards.md 에 실제 JSON 예시 포함
- [ ] code-quality.md 에 구체적 설정값 포함 (커버리지 %, lint 규칙)
- [ ] review-process.md 셀프 리뷰 체크리스트가 실제 사용 가능
- [ ] harness-evolve 수정 후 진단 실행 → health.md에 결과 기록 확인
- [ ] manifest.md에 현재 harness 전체 구성요소 정확히 등록
