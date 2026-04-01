# Step 1: Project Bootstrapping

## Meta
- PRD 참조: Section 7, Step 1 (Week 1-2)
- 선행 조건: Step 0 완료
- 담당 Agent: backend, frontend, ai-service, infra
- Workflow: feature-dev

## 목표
Turborepo 모노레포, Spring Boot 4, Next.js 16, Expo, FastAPI 프로젝트 골격을 생성하고, Docker Compose로 전체 스택을 구동 가능하게 만든다. CI/CD 파이프라인과 linter 설정을 포함한다.

## Tasks

### 1.0 기술 호환성 PoC (최우선)
> blocking issue 발견 시 즉시 ADR 작성 + 대안 결정. 이후 Task에 영향을 줄 수 있으므로 반드시 먼저 수행한다.

- [ ] Spring Boot 4.0.x + Kotlin 2.2 + Java 25 빈 프로젝트 생성
- [ ] `./gradlew build` 성공 확인
- [ ] KSP vs kapt 선택 및 검증
  - Spring Boot 4는 KSP 우선 지원
  - KSP로 annotation processing 동작 확인 (예: `@ConfigurationProperties`)
  - KSP 미지원 라이브러리 존재 시 kapt fallback 전략 결정
- [ ] `spring-security-oauth2-client` 의존성 resolution 확인
  - Spring Security 7과의 호환성 검증
  - OAuth2 auto-configuration 정상 동작 확인
- [ ] ktlint가 Kotlin 2.2 문법과 호환되는지 확인
  - `data object`, `context receivers` 등 최신 문법 파싱 테스트
- [ ] 결과 정리: 호환성 매트릭스 문서화, blocking issue 시 ADR 작성

### 1.1 모노레포 초기화
- [ ] Turborepo 설정 (turbo.json)
  - pipeline: build, lint, test, typecheck
  - cache 전략 설정 (local + remote 준비)
- [ ] apps/web -- Next.js 16 (App Router)
- [ ] apps/mobile -- Expo SDK 55 (기본 셋업)
- [ ] packages/shared -- 공유 타입, API 클라이언트
- [ ] packages/ui -- 공유 UI (NativeWind)
- [ ] packages/config -- ESLint, TS 설정
- [ ] Turborepo 타입 공유 검증
  - packages/shared 타입을 apps/web에서 import -> TypeScript 빌드 성공
  - packages/shared 타입을 apps/mobile에서 import -> Metro 번들 성공

### 1.2 Backend 프로젝트
- [ ] Spring Boot 4.0.x + Kotlin 2.2 + Java 25 (Task 1.0 결과 반영)
- [ ] Hexagonal 디렉토리 구조 (craft/auth/market/review/common)
  ```
  server/src/main/kotlin/com/aicrafthub/
    common/
      domain/          # 공유 Value Objects, Base Entity
      application/     # 공유 Use Case 인터페이스
      adapter/
        in/web/        # GlobalExceptionHandler, 공통 필터
        out/           # 공통 인프라 어댑터
    auth/
      domain/
      application/
        port/in/       # Input Ports (Use Cases)
        port/out/      # Output Ports (Repository, External)
      adapter/
        in/web/        # Controllers
        out/persistence/  # JPA Repository
        out/external/     # OAuth2 Client
    craft/ market/ review/  # 동일 구조
  ```
- [ ] Gradle 설정 (ktlint, detekt, JaCoCo)
- [ ] ApiResponse, ErrorResponse, PageResponse, ErrorCode 인터페이스 구현
- [ ] GlobalExceptionHandler 구현
- [ ] SpringDoc OpenAPI 설정
- [ ] Health check 엔드포인트 (`/api/v1/health`)
- [ ] 구조화 로깅 설정
  - Logback JSON 포맷 (logback-spring.xml)
  - 환경별 로깅 레벨 (dev: DEBUG, prod: INFO)
- [ ] Correlation ID (X-Request-Id) MDC 필터
  - 요청에 X-Request-Id 헤더 없으면 UUID 생성
  - MDC에 requestId 등록, 응답 헤더에 포함
  - 로그 패턴에 requestId 포함
- [ ] Micrometer + Actuator 기본 메트릭
  - `/actuator/health`, `/actuator/prometheus` 엔드포인트
  - JVM, HTTP 요청, DB 커넥션풀 메트릭
- [ ] 모듈 간 통신 전략 수립
  - Spring ApplicationEvent vs Module Public API 비교 후 선택
  - ADR-0004 작성 (결정 근거 포함)
- [ ] ArchUnit 테스트로 모듈 경계 강제
  - domain 레이어는 adapter 패키지 import 금지
  - 모듈 간 직접 import 금지 (예: auth -> craft 직접 참조 불가)
  - domain 레이어는 Spring/JPA 어노테이션 사용 금지

### 1.3 AI Service 프로젝트
- [ ] FastAPI + Python 3.13 프로젝트 구조
- [ ] ruff, mypy 설정 (pyproject.toml)
- [ ] ApiResponse Pydantic 모델 (Spring과 동일 구조)
- [ ] Health check 엔드포인트

### 1.4 인프라
- [ ] Docker Compose 구성
  - 인프라 서비스만 컨테이너화: PostgreSQL 18 + PGVector, Redis 8, MinIO, MailHog
  - 애플리케이션 서비스(api, ai-service, web)는 포함하지 않음
  - 개발 시에는 인프라만 `docker compose up -d`, 서비스는 로컬 직접 실행
  - 필요 시 전체 스택 프로파일 제공: `docker compose --profile full up -d`
- [ ] Testcontainers 이미지 전략 명시
  - PostgreSQL: `pgvector/pgvector:pg18` (PGVector 확장 포함)
  - Redis: `redis:8` 공식 이미지
  - 이미지 버전을 상수로 관리 (TestcontainersConfig 클래스)
- [ ] Terraform 기본 구조 (infra/)
- [ ] GitHub Actions CI (lint + test + build, 서비스별)

### 1.5 Linter/테스트 설정
- [ ] ktlint + detekt 설정 적용
- [ ] ESLint + Prettier + Tailwind sort 설정
- [ ] ruff + mypy 설정
- [ ] JUnit 5 + MockK 설정
- [ ] Vitest 설정
- [ ] pytest 설정
- [ ] Playwright E2E 인프라
  - Playwright 설치 (`@playwright/test`)
  - playwright.config.ts 설정 (baseURL, 브라우저 목록)
  - CI 연결 (GitHub Actions에서 Playwright 실행)
  - smoke test 1건: 홈 페이지 로드 확인 (`expect(page).toHaveTitle()`)

## Harness 개선
- [ ] `settings.json` permissions: detekt, ruff 명령 추가
- [ ] `CLAUDE.md` Verification: detekt, ruff 검증 명령 추가
- [ ] agents/ 각 파일에 실제 디렉토리 경로 반영
- [ ] `docs/architecture/context.md` -- C4 Context Diagram (Mermaid)
- [ ] `docs/architecture/containers.md` -- C4 Container Diagram (Mermaid)
- [ ] `docs/guides/getting-started.md`
- [ ] ADR-0001: hexagonal-architecture
- [ ] ADR-0002: turborepo-monorepo
- [ ] ADR-0003: expo-react-native
- [ ] ADR-0004: module-communication (모듈 간 통신 전략: ApplicationEvent vs Module Public API)
- [ ] API 버전 관리: 모든 컨트롤러 `/api/v1/` prefix

## 검증
- [ ] Task 1.0 PoC 통과 (blocking issue 없음 또는 대안 확보)
- [ ] `docker compose up -d` -> 인프라 컨테이너 모두 healthy
- [ ] `cd server && ./gradlew build` 성공
- [ ] `cd apps/web && npm run build` 성공
- [ ] `cd ai-service && ruff check . && mypy .` 성공
- [ ] GitHub Actions CI 녹색
- [ ] `/api/v1/health` 엔드포인트 응답 확인
- [ ] Turborepo 타입 공유: packages/shared -> apps/web, apps/mobile 빌드 성공
- [ ] Playwright smoke test 통과
- [ ] ArchUnit 모듈 경계 테스트 통과
- [ ] Correlation ID가 요청/응답/로그에 일관되게 나타남
- [ ] Actuator health/prometheus 엔드포인트 응답 확인
