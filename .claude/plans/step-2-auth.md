# Step 2: Auth + User Profile

## Meta
- PRD 참조: Section 7, Step 2 (Week 3-4)
- 선행 조건: Step 1 완료
- 담당 Agent: backend, frontend
- Workflow: feature-dev

## 목표
카카오/구글 소셜 로그인과 이메일 회원가입, JWT 인증, 사용자 프로필 CRUD를 구현한다. Hexagonal Architecture의 첫 번째 완전한 도메인 모듈을 만든다.

## 범위 조정
- **소셜 로그인(카카오/구글) 우선**: MVP 핵심 인증 수단
- **이메일 회원가입은 기본만**: 비밀번호 해시 + 로그인만 구현 (인증 링크/이메일 인증 플로우는 Phase 2로 연기)
- **이메일 인증 플로우 Phase 2 연기**: 인증 코드 발송, 인증 완료 처리, 비밀번호 재설정은 이후 구현

## Tasks

### 2.1 Domain Layer
- [ ] User 엔터티 (id, email, nickname, provider, domains[], reputationScore)
- [ ] Value Objects
  - Email: 형식 검증, 정규화 (소문자 변환, 공백 제거)
  - Nickname: 길이 제한 (2-20자), 허용 문자 규칙
  - Provider enum: KAKAO, GOOGLE, EMAIL
  - UserId: UUID 기반 식별자
- [ ] Domain Service (UserDomainService)
  - 중복 이메일 검사 로직
  - 비밀번호 정책 검증 (최소 8자, 영문+숫자+특수문자)
- [ ] Domain Exceptions
  - UserNotFoundException
  - DuplicateEmailException
  - InvalidPasswordException
  - InvalidProviderException

### 2.2 Application Layer
- [ ] RegisterUseCase (이메일 회원가입)
  - 비밀번호 해시 처리 (BCrypt)
  - 이메일 중복 검사
  - 인증 링크 발송 없이 즉시 가입 완료
- [ ] SocialLoginUseCase (소셜 로그인)
  - 최초 로그인 시 자동 회원가입
  - 기존 회원 시 로그인 처리
  - 소셜 프로필 정보 동기화
- [ ] EmailLoginUseCase (이메일 로그인)
  - 비밀번호 검증
  - 로그인 실패 횟수 제한 (5회, 15분 잠금)
- [ ] RefreshTokenUseCase (JWT 갱신)
  - Refresh Token Rotation (RTR) 적용
- [ ] ProfileUseCase (프로필 CRUD)
  - 프로필 조회, 수정
  - 닉네임 변경 (중복 검사 포함)
- [ ] Output Ports
  - UserRepository: 사용자 CRUD
  - TokenProvider: JWT 생성/검증
  - RefreshTokenStore: Refresh Token 저장/조회/삭제
  - PasswordEncoder: 비밀번호 해시/검증

### 2.3 Adapter Layer

#### Spring Security 7 + JWT 설정
- [ ] SecurityFilterChain 구성
  - stateless 세션 정책
  - JWT 인증 필터 (OncePerRequestFilter)
  - 공개 API 경로 설정 (/api/v1/auth/**, /api/v1/health, /actuator/**)
  - CORS 설정: 개발 환경 localhost:3000, 프로덕션 도메인
  - CSRF 비활성화 (stateless API)

#### JWT 보안 아키텍처
- [ ] Access Token 설정
  - 만료: 15분
  - 서명: RS256 (비대칭키)
  - Claims: sub(userId), roles, iat, exp, jti
- [ ] Refresh Token Rotation (RTR)
  - 갱신 시 old token 즉시 무효화
  - 재사용 감지 시 해당 사용자의 전체 세션 무효화 (token theft 방어)
  - Refresh Token 만료: 7일
- [ ] Refresh Token 저장 전략
  - Redis: TTL 기반 자동 만료 (primary store)
  - DB: 감사 로그용만 (발급/사용/무효화 이력)
- [ ] Access Token 블랙리스트 (로그아웃 시)
  - Redis SET에 jti 저장
  - TTL = Access Token의 남은 만료 시간
  - JWT 인증 필터에서 블랙리스트 확인

#### OAuth2 어댑터
- [ ] Google OAuth2 설정
  - 표준 Spring Security OAuth2 Client 사용
  - OpenID Connect 기반 사용자 정보 취득
- [ ] 카카오 OAuth2 커스텀 처리
  - 카카오 전용 UserInfo 엔드포인트 (`/v2/user/me`)
  - 닉네임: `kakao_account.profile.nickname`
  - 프로필 이미지: `kakao_account.profile.profile_image_url`
  - 이메일: `kakao_account.email` (동의 항목에 따라 nullable)
  - Spring Security OAuth2 Client 커스텀 OAuth2UserService 구현
  - CustomOAuth2UserRequest -> User 도메인 매핑

#### Persistence 어댑터
- [ ] UserJpaEntity + JPA 매핑
- [ ] UserJpaRepository (Spring Data JPA)
- [ ] UserRepositoryAdapter: JpaEntity <-> Domain Model 매핑
- [ ] RefreshTokenJpaEntity (감사 로그용)

#### Web 어댑터
- [ ] AuthController (`/api/v1/auth/*`)
  - POST /login (이메일 로그인)
  - POST /register (이메일 회원가입)
  - POST /refresh (토큰 갱신)
  - POST /logout (로그아웃 + 블랙리스트)
  - GET /oauth2/kakao (카카오 로그인 리다이렉트)
  - GET /oauth2/google (구글 로그인 리다이렉트)
  - GET /oauth2/callback/{provider} (OAuth2 콜백)
- [ ] UserController (`/api/v1/users/*`)
  - GET /me (내 프로필)
  - PUT /me (프로필 수정)
  - GET /{userId} (공개 프로필)

#### Correlation ID 연동
- [ ] Step 1에서 만든 MDC 필터가 auth 모듈에서 정상 동작 확인
- [ ] 인증 실패 로그에 requestId 포함
- [ ] API 응답 헤더에 X-Request-Id 포함 확인

### 2.4 Database
- [ ] Flyway V1__create_users_table.sql
  ```sql
  CREATE TABLE users (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    email VARCHAR(255) UNIQUE,
    password_hash VARCHAR(255),
    nickname VARCHAR(50) NOT NULL UNIQUE,
    provider VARCHAR(20) NOT NULL,  -- KAKAO, GOOGLE, EMAIL
    provider_id VARCHAR(255),
    profile_image_url VARCHAR(500),
    domains TEXT[],
    reputation_score INTEGER DEFAULT 0,
    login_fail_count INTEGER DEFAULT 0,
    locked_until TIMESTAMPTZ,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW(),
    updated_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
  );
  CREATE INDEX idx_users_email ON users(email);
  CREATE INDEX idx_users_provider ON users(provider, provider_id);
  ```
- [ ] Flyway V2__create_refresh_tokens_table.sql
  ```sql
  -- Audit log only (primary store is Redis)
  CREATE TABLE refresh_token_logs (
    id UUID PRIMARY KEY DEFAULT gen_random_uuid(),
    user_id UUID NOT NULL REFERENCES users(id),
    token_jti VARCHAR(255) NOT NULL,
    action VARCHAR(20) NOT NULL,  -- ISSUED, USED, REVOKED, THEFT_DETECTED
    ip_address VARCHAR(45),
    user_agent TEXT,
    created_at TIMESTAMPTZ NOT NULL DEFAULT NOW()
  );
  CREATE INDEX idx_refresh_token_logs_user ON refresh_token_logs(user_id);
  CREATE INDEX idx_refresh_token_logs_jti ON refresh_token_logs(token_jti);
  ```

### 2.5 Frontend (Next.js)

#### 인증 상태 관리
- [ ] JWT 저장: httpOnly 쿠키 (App Router + RSC 환경 표준)
  - Set-Cookie: SameSite=Lax, Secure, HttpOnly, Path=/
  - Access Token + Refresh Token 각각 별도 쿠키
- [ ] middleware.ts 인증 미들웨어
  - 쿠키 기반 인증 상태 확인
  - Access Token 만료 시 자동 갱신 (Refresh Token으로)
  - 갱신 실패 시 로그인 페이지 리다이렉트
  - 보호 경로 패턴 매칭 (/dashboard/**, /profile/**)
- [ ] Server Component에서 토큰 접근
  - `cookies()` API로 토큰 읽기
  - 서버 사이드 API 호출 시 쿠키 전달

#### 페이지
- [ ] 로그인 페이지 (`/login`)
  - 카카오 로그인 버튼 (카카오 SDK 스타일 가이드 준수)
  - 구글 로그인 버튼
  - 이메일/비밀번호 로그인 폼
- [ ] 회원가입 페이지 (`/register`)
  - 이메일, 비밀번호, 닉네임 입력
  - 실시간 유효성 검사 (이메일 형식, 비밀번호 강도, 닉네임 중복)
- [ ] 프로필 페이지 (`/profile`)
  - 프로필 조회/수정
  - 닉네임 변경, 도메인 설정

#### API 타입
- [ ] packages/shared에 auth API 타입 정의
  - LoginRequest, LoginResponse
  - RegisterRequest, RegisterResponse
  - RefreshRequest, RefreshResponse
  - UserProfile, UpdateProfileRequest

### 2.6 i18n 기반 에러 메시지
- [ ] AuthErrorCode enum (AU0001~)
  - AU0001: INVALID_CREDENTIALS
  - AU0002: DUPLICATE_EMAIL
  - AU0003: DUPLICATE_NICKNAME
  - AU0004: INVALID_TOKEN
  - AU0005: TOKEN_EXPIRED
  - AU0006: ACCOUNT_LOCKED
  - AU0007: INVALID_PROVIDER
  - AU0008: SOCIAL_LOGIN_FAILED
- [ ] messages.properties / messages_ko.properties (auth 관련)

## Harness 개선
- [ ] `docs/architecture/containers.md` 업데이트 (auth 모듈)
- [ ] ADR-0005: jwt-oauth2-strategy
  - JWT 저장 위치: httpOnly 쿠키 선택 이유 (localStorage/sessionStorage 대비)
  - Refresh Token Rotation (RTR) 채택 근거
  - Access Token 블랙리스트 전략 (Redis SET + TTL)
  - RS256 비대칭키 선택 이유 (HS256 대비, 서비스 확장 시 이점)
  - 카카오 OAuth2 커스텀 처리 필요 이유
- [ ] `docs/api/guides/authentication.md` (OAuth2 흐름, JWT 사용법)
- [ ] `docs/troubleshooting/auth.md` 실제 에러 추가

## 검증

### Unit Test
- [ ] Domain: User 엔터티 생성/검증, Value Object 검증
- [ ] Domain: UserDomainService (중복 검사, 비밀번호 정책)
- [ ] Application: JWT 생성/검증, RTR 로직
- [ ] Application: 각 UseCase (MockK으로 Port mock)

### Integration Test (Testcontainers)
- [ ] Persistence: UserRepository CRUD
- [ ] Persistence: RefreshTokenStore (Redis)
- [ ] OAuth2: mock provider로 소셜 로그인 플로우
- [ ] Auth API: 전체 인증 플로우 (회원가입 -> 로그인 -> 갱신 -> 로그아웃)

### OWASP 보안 체크
- [ ] SQL Injection: 파라미터화된 쿼리만 사용 (JPA Criteria/JPQL 바인딩)
- [ ] XSS: 사용자 입력(닉네임 등) sanitize
- [ ] CORS: 허용된 origin만 접근 가능
- [ ] CSRF: httpOnly 쿠키 + SameSite=Lax 설정
- [ ] Brute Force: 로그인 실패 횟수 제한 + 계정 잠금

### 수동 테스트
- [ ] 카카오 로그인 -> 프로필 수정 -> 로그아웃 -> 재로그인
- [ ] 구글 로그인 -> 프로필 확인
- [ ] 이메일 회원가입 -> 로그인 -> 토큰 갱신 -> 로그아웃
- [ ] 만료된 Access Token으로 요청 -> 401 응답 확인
- [ ] 무효화된 Refresh Token 재사용 -> 전체 세션 무효화 확인
- [ ] API 응답이 ApiResponse 포맷 준수 확인
- [ ] 에러 응답이 ErrorResponse 포맷 + i18n 동작 확인
- [ ] Correlation ID가 인증 관련 로그/응답에 일관되게 포함 확인
