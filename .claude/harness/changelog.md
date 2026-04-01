# Harness Changelog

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
