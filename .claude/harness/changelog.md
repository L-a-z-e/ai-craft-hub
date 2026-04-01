# Harness Changelog

## [Evolve E2] 2026-04-02 — 빠른 확인 + Hexagonal 구조 가이드

### Prescriptions

| ID | 카테고리 | 처방 | 상태 | 효과 증거 |
|----|---------|------|------|----------|
| E2-01 | Skill | hexagonal-guide 스킬 생성 (4 bundles) + rules에서 참조 | applied | — |
| E2-02 | Rule | coding.md에 빈 스캐폴딩 디렉토리 금지 규칙 추가 | applied | — |

### E1 처방 효과 업데이트

| ID | 판정 |
|----|------|
| E1-01 | verified (manifest ↔ skills 일치) |
| E1-05 | verified (Stage 1 유지) |

### Added
- `skills/hexagonal-guide/` — 4 bundles (package-structure, file-placement, dependency-rules, decision-examples)

### Modified
- `rules/tech-stack.md`, `rules/coding.md` — hexagonal-guide 참조 추가, 빈 스캐폴딩 금지

### Removed
- 빈 스캐폴딩 디렉토리 20개 삭제

## [Evolve E1] 2026-04-01 — 전체 진단

### Prescriptions

| ID | 카테고리 | 처방 | 상태 | 효과 증거 |
|----|---------|------|------|----------|
| E1-01 | 구조 정합성 | manifest.md에 docs skill 등록 | applied | — |
| E1-02 | Bundle | error-patterns.md에 MockK + value class 패턴 추가 | applied | — |
| E1-03 | Bundle | spring.md에 SB4 context test 설정 가이드 추가 | applied | — |
| E1-04 | Rule | coding.md에 모듈 간 의존 방향 규칙 추가 | applied | — |
| E1-05 | Stage | Stage 0 → Stage 1 전환 | applied | — |

### Added
- `harness/error-patterns.md` EP-006: MockK + value class 패턴
- `dependency-check/bundles/spring.md` SB4 Context Test 설정 가이드 섹션
- `rules/coding.md` 모듈 간 의존 방향 규칙

### Modified
- `harness/manifest.md` docs skill 등록, Stage 1 전환
- `harness/health.md` P1-P9 점수 업데이트

## [Step 2-A] 2026-04-01 — Auth 의존성 검증

### Modified
- `skills/dependency-check/bundles/spring.md` — 검증된 호환 버전 7개 추가 (JJWT 0.13.0, Flyway BOM, BC 1.83, TC 2.0.4, Redis TC 2.2.4)

### 발견사항
- Flyway: SB4에서 `flyway-core` 단독 사용 시 auto-config 안됨 → `spring-boot-starter-flyway` 필수
- Testcontainers 2.0: artifact명 prefix 변경 (`postgresql` → `testcontainers-postgresql`)

## [Step 0] 2026-03-31 — Foundation

### Added
- `.claude/rules/code-quality.md` — Backend/Frontend/AI Service lint, 문서화, 테스트 규칙
- `.claude/harness/` 관리 디렉토리 (manifest, changelog, health)
- `docs/templates/` — ADR (5섹션), troubleshooting (SRE 5섹션), runbook
- `docs/api/response-standards.md` — ApiResponse, ErrorResponse, PageResponse, i18n
- `docs/troubleshooting/` — 6 기술별 디렉토리 + 마스터 인덱스 + 19 시드 항목
- `docs/guides/review-process.md` — 셀프 리뷰 체크리스트 + AI 리뷰 가이드
- `.github/PULL_REQUEST_TEMPLATE.md` — What/Why/How + 5개 체크리스트

### Modified
- `rules/core.md` — Problem Solving 5단계 확장 (+ troubleshooting 검색 + 해결 후 기록)
- `workflows/feature-dev.md` — API spec 초안 (Step 1) + 문서 업데이트 확인 (Step 4) 추가
- `workflows/bug-fix.md` — troubleshooting 항목 추가를 완료 조건에 명시
- `~/.claude/skills/harness-init/SKILL.md` — harness/ 디렉토리 생성 로직 추가
- `~/.claude/skills/harness-evolve/SKILL.md` — health.md/changelog.md/manifest.md 자동 업데이트 추가

## [Init] 2026-03-31 — Bootstrap (harness-init)

### Created
- `.claude/CLAUDE.md` — Decision Sequence 진입점 (~65줄)
- `.claude/rules/core.md` — Git 컨벤션, 문제 해결, 코딩 표준
- `.claude/rules/tech-preferences.md` — 기술 스택 버전, 아키텍처 패턴
- `.claude/settings.json` — 3 hooks (validate-commit, check-claude-md-size, auto-session-context)
- `.claude/agents/` — 4 agents (backend, frontend, ai-service, infra)
- `.claude/workflows/` — 3 workflows (feature-dev, bug-fix, tech-decision)
- `.claude/docs/decision-trees/` — 28 아키텍처 의사결정 가이드
- `.claude/plans/ai-craft-hub-prd.md` — Product Requirements Document
- `.claude/plans/master-plan.md` + step-0~5 plans
