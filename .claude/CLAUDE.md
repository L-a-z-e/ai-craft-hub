# AI Craft Hub
도메인 전문가들이 AI 활용 체계(harness/skill)를 구축·검증·공유·거래하는 플랫폼
Tech: Java 25 / Kotlin 2.3.20 / Spring Boot 4.0.5 / Next.js 16 / Expo SDK 55 / Python 3.13
Architecture: Hexagonal (Ports & Adapters) + Modular Monolith
Harness: v1.0

## How to Work
- 코드 작업 → Plan 생성
- 이전 작업 이어가기 → .claude/sessions/ 확인
- 의존성 추가 → `/dependency-check` 실행
- PRD → .claude/plans/ai-craft-hub-prd.md
- 응답은 한국어, 기술 용어는 영어

## Rules
settings.json hooks (자동 강제) > rules/*.md (명시적 규칙) > 에이전트 판단
- rules/git.md — Git 컨벤션
- rules/tech-stack.md — 스택 버전 + 아키텍처 제약
- rules/coding.md — 코딩 규칙

## Project Structure
```
apps/web/          Next.js 16 (App Router) — 마켓플레이스 웹
apps/mobile/       Expo SDK 55 (React Native) — 모바일 앱
packages/shared/   공유 타입, API 클라이언트
packages/ui/       공유 UI 컴포넌트 (NativeWind)
server/            Spring Boot 4 + Kotlin (Hexagonal Architecture)
ai-service/        FastAPI (Python 3.13) — AI 품질 분석, 추천
infra/             Terraform (AWS), K8s manifests, Dockerfiles
```

## Verification
- Lint (server): `cd server && ./gradlew ktlintCheck`
- Test (server): `cd server && ./gradlew test`
- Build (server): `cd server && ./gradlew build`
- Lint (web): `cd apps/web && pnpm lint`
- Test (web): `cd apps/web && pnpm test`
- Build (web): `cd apps/web && pnpm build`
- Lint (ai): `cd ai-service && source .venv/bin/activate && ruff check .`
- Type (ai): `cd ai-service && source .venv/bin/activate && mypy app/`
- Test (ai): `cd ai-service && source .venv/bin/activate && pytest tests/`

## Boundaries
- .env, credentials, secret key 등 민감 정보 커밋 금지
- 프로덕션 DB 직접 접근/수정 금지
- force push 금지
- 사용자 데이터/스킬 콘텐츠 무단 삭제 금지

## References
rules/              강제 규칙
skills/             트리거 기반 절차 가이드
agents/             전문가 풀
workflows/          작업별 플로우
plans/              PRD 및 계획서
