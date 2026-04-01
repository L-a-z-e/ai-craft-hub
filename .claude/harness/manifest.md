# Harness Manifest

Stage: 1 (Foundation) | Version: 1.0 | 최종 업데이트: 2026-04-02

## Agents (4)

| ID | 파일 | 목적 | 상태 |
|----|------|------|------|
| backend | agents/backend.md | Spring Boot 4 + Kotlin Hexagonal | active |
| frontend | agents/frontend.md | Next.js 16 + Expo SDK 55 | active |
| ai-service | agents/ai-service.md | FastAPI + LLM gateway | active |
| infra | agents/infra.md | Docker/K8s/AWS/Terraform | active |

## Workflows (3)

| ID | 파일 | 패턴 | 트리거 | 상태 |
|----|------|------|--------|------|
| feature-dev | workflows/feature-dev.md | fan-out/fan-in + create-verify | 새 기능 개발 | active |
| bug-fix | workflows/bug-fix.md | expert-pool + create-verify | 버그/에러 | active |
| tech-decision | workflows/tech-decision.md | expert-pool | 기술 선택 | active |

## Rules (3)

| ID | 파일 | 범위 | 상태 |
|----|------|------|------|
| git | rules/git.md | commit 포맷, branch 규칙 | active |
| tech-stack | rules/tech-stack.md | 스택 버전, 아키텍처 제약 | active |
| coding | rules/coding.md | 코딩 규칙, 에러 처리 원칙 | active |

## Skills (1)

| ID | 파일 | 트리거 | 상태 |
|----|------|--------|------|
| dependency-check | skills/dependency-check/ | 새 의존성 추가 시 | active |
| docs | skills/docs/ | 문서 생성/업데이트 시 | active |
| hexagonal-guide | skills/hexagonal-guide/ | 모듈 생성, 패키지 구조, 의존 판단 시 | active |
| naming | skills/naming/ | 새 파일, 클래스, 함수, 변수명 작성 시 | active |

### dependency-check 구조
```
skills/dependency-check/
  SKILL.md           — 판단 흐름 (스택별 bundle 라우팅)
  bundles/spring.md  — Spring Boot 체크리스트 + 검증된 호환 버전
  bundles/fastapi.md — FastAPI 체크리스트
  bundles/frontend.md — Frontend 체크리스트
```

## Hooks (4)

| ID | 파일 | 트리거 | 목적 | 강제 레벨 |
|----|------|--------|------|----------|
| validate-commit | hooks/validate-commit.sh | PreToolUse(Bash) | AI 도구명/Co-Authored-By 차단 | L3 (차단) |
| check-claude-md-size | hooks/check-claude-md-size.sh | PostToolUse(Write/Edit) | 100줄 초과 경고 | L2 (경고) |
| auto-session-context | hooks/auto-session-context.sh | PostToolUse(Write/Edit/Read) | session/context 자동 생성 | L1 (안내) |
| build-fail-guard | hooks/build-fail-guard.sh | PostToolUse(Bash) | 빌드/테스트 실패 시 분석 강제 | L2 (경고) |

## Budget

| 리소스 | 현재 | 한도 | 사용률 |
|--------|------|------|--------|
| Agents | 4 | 9 | 44% |
| Workflows | 3 | 7 | 43% |
| Rules | 3 | 10 | 30% |
| Skills | 4 | — | — |
| Hooks | 4 | — | — |
| CLAUDE.md | 51줄 | 100줄 | 51% |
| 지침 수 | 18 | 50 | 36% |
