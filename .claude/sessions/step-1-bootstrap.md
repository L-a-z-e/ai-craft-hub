# Session State
Plan: /Users/laze/Laze/Project/ai-craft-hub/.claude/plans/step-1-bootstrap.md

## Completed
### 1.0 기술 호환성 PoC
- Java 25.0.2 (SDKMAN), Node.js 24.14.1 (NVM), Python 3.13.12 (brew) 설치
- Kotlin 2.3.20 + Spring Boot 4.0.5 + Gradle 9.4.1 + KSP 2.3.6 조합 검증
- PRD의 "Kotlin 2.2"는 outdated → 2.3.20으로 업그레이드
- KSP 독립 버전 체계 확인 (2.3.6, Kotlin 버전과 분리)
- 컴파일 성공, 테스트는 DB 미연결로 예상된 실패
- tech-preferences.md 업데이트 완료

### 1.1 Turborepo 모노레포 초기화
- pnpm workspace + turbo.json 설정
- packages/shared (ApiResponse, ErrorResponse, PageResponse 타입 정의)
- packages/ui (빈 셋업)
- packages/config (빈 셋업)
- apps/web (Next.js 16, shared 타입 import 검증, 빌드 성공)
- apps/mobile (Expo SDK 55 기본 셋업)

### 1.2 Backend 프로젝트 (Hexagonal + 구조화 로깅 + ArchUnit)
- Hexagonal 디렉토리 구조: common/auth/craft/market/review (inbound/outbound)
- Gradle: ktlint 14.2.0, JaCoCo 0.8.14, detekt는 Kotlin 2.3 미지원으로 비활성화
- 공통 응답: ApiResponse, ErrorResponse, PageResponse, ErrorCode, BusinessException
- GlobalExceptionHandler, SecurityConfig (bootstrap용 permitAll)
- SpringDoc OpenAPI 3.0.1 (Spring Boot 4 전용)
- Health check /api/v1/health
- 구조화 로깅: logback-spring.xml (dev: console, prod: JSON), CorrelationIdFilter
- ArchUnit: layer dependency, domain purity, module boundary 테스트 9개 통과
- KDoc 한국어 전환 완료
- `./gradlew build` 성공

### Harness 재구조화
- rules/ 재구조화: core.md + tech-preferences.md + code-quality.md 삭제 → git.md + tech-stack.md + coding.md (86지침 → 18지침)
- dependency-check 스킬: SKILL.md + bundles/ (spring.md, fastapi.md, frontend.md) 구조화
- build-fail-guard.sh hook 추가 (빌드 실패 시 분석 강제 리마인더)
- CLAUDE.md 정리 (중복 제거, skills 참조 추가)
- harness-evolve 빠른 진단 실행, health.md 갱신

### 1.3 AI Service (FastAPI)
- FastAPI 0.135.2 + Python 3.13 프로젝트 구조 (app/api, app/core, app/llm, app/models)
- ruff 0.15.8 + mypy 1.19.1 설정 (pyproject.toml)
- ApiResponse, ErrorResponse, PageResponse Pydantic 모델 (Spring과 동일 구조)
- Health check /api/v1/health
- ruff check, mypy, pytest 전부 통과

### 1.4 인프라 (Docker Compose + CI)
- docker-compose.yml: PostgreSQL 18+PGVector, Redis 8, MinIO, MailHog (인프라만)
- full 프로파일: api, ai-service 포함 (Dockerfile 미작성, 스켈레톤만)
- Terraform 기본 구조 (infra/environments/dev/main.tf)
- GitHub Actions CI: server/web/ai-service 3 job 병렬 (ci.yml)
- mailhog arm64 미지원 경고 있으나 동작에 지장 없음

### 1.5 Linter/테스트 + Playwright
- ESLint 10 + Prettier 3.8 + prettier-plugin-tailwindcss (flat config)
- Next.js 16에서 `next lint` 제거 → `eslint .`로 변경
- Vitest 4.1 + @testing-library/react 설정, smoke test 1건 통과
- Tailwind CSS 4 + PostCSS 설정
- Playwright 1.58 설치, config + smoke spec 작성
- CLAUDE.md Verification 갱신, settings.json permissions 갱신

### 1.H Harness 개선
4개 Phase로 나누어 진행. 각 Phase에서 3+ 에이전트 토론 후 적용.

**범위 구분:**
- 글로벌 스킬: `~/.claude/skills/harness-init/`, `~/.claude/skills/harness-evolve/`
- 프로젝트 로컬: `.claude/` 내 rules/, skills/, hooks/, harness/, CLAUDE.md

**Phase A: manifest 정합성 복구 + CLAUDE.md 복원** ✅
- manifest.md 동기화 완료 (rules, skills, hooks 섹션 갱신, decision-trees 허위 등록 제거)
- CLAUDE.md Tech:, Harness: 헤더 복원

**Phase B: harness-evolve 재설계** ✅
- SKILL.md 299줄 → 81줄 (판단 흐름만)
- bundles/ 9개 파일 생성 (health-scoring, diagnosis-quality, prescription-tracking, evidence-patterns, prescription-categories, gc-checklist, output-formats, placement-litmus, skill-gate)
- 7 Step 구조 (건강진단 + 처방효과측정 + 패턴분석 + 처방+배치 + Skill검증 + GC + 적용)

**Phase C: 오류 학습 루프 구축** ✅
- harness/error-patterns.md 신설 (해결 5건 + 미해결 2건 기록)
- coding.md에 "에러 해결 후 → bundle/error-patterns 기록" 연결 추가
- 프로젝트 `harness/error-patterns.md` 신설
- `rules/coding.md` 에러 처리 → problem-solving + skill 연결

**Phase D: harness-init 동기화 + hook 품질 개선** ✅
- harness-init settings.json 템플릿에 기본 hook 2개 + git permissions 추가
- harness-init health.md 템플릿에 진단 이력 테이블 명시
- validate-commit.sh: 전체 명령 검색 → commit message만 검사 + AI 도구 패턴 구체화

### ADR
- 4건 작성 후 삭제. 이미 구현된 결정에 ADR은 불필요, 미구현 결정은 시점이 아님.
- ADR은 실제로 결정이 필요한 시점에 작성한다.
- docs 스킬(skills/docs/) 생성 완료. ADR 작성 시 bundles/adr.md 참조.

## Status: COMPLETED (2026-04-01)
