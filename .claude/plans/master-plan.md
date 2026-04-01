# AI Craft Hub - Master Plan

## Overview
- **PRD**: `.claude/plans/ai-craft-hub-prd.md`
- **메타 plan**: `.claude/plans/development-master-plan.md`
- **Phase**: 1 (MVP, 13주 — 12주 작업 + 1주 버퍼)
- **현재 Stage**: 0 (Bootstrap)

## Progress Tracker

| Step | Plan | Session | Context | 기간 | Status |
|------|------|---------|---------|------|--------|
| 0 | [step-0-foundation.md](step-0-foundation.md) | [session](../../sessions/step-0-foundation.md) | [context](../../contexts/step-0-foundation.md) | 완료 | `[x]` Done |
| 1 | [step-1-bootstrap.md](step-1-bootstrap.md) | [session](../../sessions/step-1-bootstrap.md) | [context](../../contexts/step-1-bootstrap.md) | Week 1-2 | `[ ]` Not Started |
| 2 | [step-2-auth.md](step-2-auth.md) | [session](../../sessions/step-2-auth.md) | [context](../../contexts/step-2-auth.md) | Week 3-4 | `[ ]` Not Started |
| - | Week 4 금요일: **회고 + 계획 조정** | | | | |
| 3 | [step-3-craft-builder.md](step-3-craft-builder.md) | [session](../../sessions/step-3-craft-builder.md) | [context](../../contexts/step-3-craft-builder.md) | Week 5-7 | `[ ]` Not Started |
| - | Week 7: **Dogfooding** (직접 스킬 5개 생성) | | | | |
| 4a | [step-4a-craft-market.md](step-4a-craft-market.md) | [session](../../sessions/step-4a-craft-market.md) | [context](../../contexts/step-4a-craft-market.md) | Week 8-9 | `[ ]` Not Started |
| 4b | [step-4b-ai-quality.md](step-4b-ai-quality.md) | [session](../../sessions/step-4b-ai-quality.md) | [context](../../contexts/step-4b-ai-quality.md) | Week 10 | `[ ]` Not Started |
| - | Week 10 금요일: **회고 + Alpha 피드백** | | | | |
| 5 | [step-5-integration.md](step-5-integration.md) | [session](../../sessions/step-5-integration.md) | [context](../../contexts/step-5-integration.md) | Week 11-12 | `[ ]` Not Started |
| - | Week 13: **버퍼** (지연분 처리 + 최종 QA) | | | | |

## Cross-Cutting Concerns

| Concern | Step 0 | Step 1 | Step 2 | Step 3 | Step 4a | Step 4b | Step 5 |
|---------|--------|--------|--------|--------|---------|---------|--------|
| 문서 템플릿 | **생성** | 적용 | 적용 | 적용 | 적용 | 적용 | 최종 검증 |
| 코드 품질 | **규칙 정의** | Lint+ArchUnit | 첫 적용 | 누적 검증 | 누적 검증 | 누적 검증 | 전체 감사 |
| 테스트 전략 | **정의** | 프레임워크+E2E인프라 | Unit+Integ | Unit+Integ | +E2E | +성능 | E2E 전체 |
| CI/CD | **구조 정의** | 기본 파이프라인 | 확장 | 확장 | 확장 | 확장 | **완성** |
| API 표준 | **포맷 정의** | 공통 래퍼 | auth API | craft API | market API | ai API | 전체 검증 |
| DB Migration | **컨벤션 정의** | Flyway 설정 | V1~V3 | V4~V8 | V9~V12 | V13~V15 | 최종 정리 |
| Error Handling | **패턴 정의** | 공통 핸들러 | auth 에러 | craft 에러 | market 에러 | ai 에러 | 전체 검증 |
| Troubleshooting | **템플릿+시드** | - | auth 실전 | skill 실전 | market 실전 | ai 실전 | **종합 색인** |
| 로깅/모니터링 | - | **구조화 로깅** | Correlation ID | - | - | - | CloudWatch 연결 |
| 보안 감사 | - | - | **OWASP 체크** | OWASP 체크 | OWASP 체크 | OWASP 체크 | 침투 테스트 |
| 모듈 간 통신 | - | **ADR 결정** | 첫 적용 | craft→auth | market→craft | ai→craft | 전체 검증 |

## Phase 2 연기 목록 (Backlog)

| 항목 | 원래 Step | 연기 이유 |
|------|-----------|-----------|
| 알림 시스템 (WebSocket/SSE) | Step 5 | 배포 집중 시점에 새 기술 추가는 리스크 |
| 유료 스킬 접근 제어 (프리뷰 vs 전체) | Step 4 | Phase 1에서 유료 거래 자체가 없음 |
| Harness 도메인 엔터티 | Step 3 | 핵심은 Skill, Harness는 스킬 조합 고도화 |
| 이메일 인증 플로우 | Step 2 | MVP에서는 소셜 로그인 우선, 이메일은 기본만 |
| Pro 구독, 유료 거래 | Phase 2 | PRD 원래 계획대로 |
| 디지털 워터마크 | Phase 2 | PRD 원래 계획대로 |
| OpenSearch 도입 | Phase 2 | PostgreSQL FTS로 MVP 충분 |

## Harness Evolution

| Step | Harness 변경 사항 |
|------|-------------------|
| 0 | `rules/code-quality.md`, 문서 템플릿, troubleshooting, harness 관리 체계 |
| 1 | settings.json 확장, ArchUnit, 구조화 로깅, ADR 4건 (hexagonal, turborepo, expo, module-communication) |
| 2 | ADR 1건 (jwt-oauth2), auth troubleshooting 실전 |
| 3 | ADR 2건 (skill-md-format, version-control), craft troubleshooting 실전 |
| 4a | ADR 1건 (search-strategy), market troubleshooting 실전 |
| 4b | ADR 2건 (quality-scoring, caching), ai troubleshooting 실전 |
| 5 | `workflows/deploy.md` 신규, runbooks, CI/CD 완성, troubleshooting 종합 색인 |

## Dependencies

```
Step 0 → Step 1 → Step 2 → Step 3 → Step 4a → Step 4b → Step 5
                                         │
                                         └─ (ai-service 골격은 Step 3 초반 착수 가능)
```
