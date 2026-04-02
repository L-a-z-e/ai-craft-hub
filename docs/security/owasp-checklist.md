# OWASP Top 10 보안 체크리스트 — Auth 모듈

Step 2 Auth 구현 대상. 각 항목별 구현 상태와 방어 메커니즘 기록.

## 점검 결과 요약

| # | 위협 | 상태 | 방어 메커니즘 |
|---|------|------|-------------|
| A01 | Broken Access Control | ✅ | SecurityConfig URL 패턴 + @AuthenticationPrincipal |
| A02 | Cryptographic Failures | ✅ | RS256 비대칭키 + BCrypt 해시 |
| A03 | Injection | ✅ | JPA 파라미터 바인딩 (raw SQL 없음) |
| A04 | Insecure Design | ✅ | Hexagonal Architecture + ArchUnit 강제 |
| A05 | Security Misconfiguration | ✅ | CORS 제한 + CSRF 비활성(stateless) + httpOnly Cookie + Security Headers |
| A06 | Vulnerable Components | ✅ | dependency-check 스킬 + Dependabot 자동 PR |
| A07 | Auth Failures | ✅ | 5회 잠금 + 모호한 에러 메시지 + RTR 도난 탐지 + Rate Limiting |
| A08 | Data Integrity Failures | ✅ | JWT RS256 서명 검증 |
| A09 | Logging Failures | ✅ | CorrelationId MDC + 구조화 로깅 + 감사 로그 |
| A10 | SSRF | N/A | 현재 외부 URL 호출 없음 (OAuth는 Spring Security가 처리) |

## 상세

### A01: Broken Access Control

**구현**:
- `SecurityConfig.kt`: URL 패턴별 접근 제어
  - `/api/v1/auth/login, /register, /refresh` → permitAll
  - `/api/v1/users/me` → authenticated
  - `GET /api/v1/users/{userId}` → permitAll (공개 프로필)
  - 나머지 → authenticated
- `@AuthenticationPrincipal UserId`: Controller에서 현재 사용자 ID 자동 주입
- 프로필 수정: 본인 프로필만 수정 가능 (userId 일치 확인)

**미구현 (Phase 2)**:
- Role 기반 접근 제어 (ADMIN, CREATOR, CONSUMER)
- 리소스 소유권 검증 (하네스 수정 시 본인 소유 확인)

### A02: Cryptographic Failures

**구현**:
- 비밀번호: BCrypt 해시 (cost factor 10)
- JWT: RS256 비대칭키 서명 (2048-bit RSA)
- Refresh Token: Redis에 저장 (메모리, TTL 자동 만료)
- 키 관리: dev=자동 생성+경고, prod=Secrets Manager에서 PEM 로드

**주의사항**:
- 비밀번호가 로그에 기록되지 않도록 `@JsonIgnore` 또는 DTO 분리
- JWT payload에 민감 정보 포함 금지 (sub=userId만)

### A03: Injection (SQL/NoSQL)

**구현**:
- Spring Data JPA: 파라미터화된 쿼리만 사용
- raw SQL 없음 (`@Query` 사용 안 함)
- 사용자 입력 검증: Value Object init 블록 (Email, Nickname, Password)
- Bean Validation: `@Valid` + `@NotBlank`, `@Size`, `@Email`

### A04: Insecure Design

**구현**:
- Hexagonal Architecture: domain에 기술 의존 금지 (ArchUnit 강제)
- Value Object: 타입 안전성 (Email 자리에 Password 넣을 수 없음)
- 불변 엔터티: User 상태 변경 시 새 인스턴스 반환
- 모듈 경계: auth ↔ craft ↔ market ArchUnit으로 직접 의존 금지

### A05: Security Misconfiguration

**구현**:
- CORS: `allowedOrigins` 외부화 (application.yml), 특정 origin만 허용
- CSRF: 비활성 (stateless API, httpOnly Cookie + SameSite=Lax로 대체)
- Session: STATELESS 정책
- Cookie: HttpOnly + Secure(prod) + SameSite=Lax
- 기본 에러 페이지: GlobalExceptionHandler가 일관된 JSON 응답

**Phase 5.5 추가**:
- Security Headers (SecurityConfig):
  - X-Content-Type-Options: nosniff
  - X-Frame-Options: DENY
  - Referrer-Policy: strict-origin-when-cross-origin
  - Permissions-Policy: camera=(), microphone=(), geolocation=()

**미구현**:
- CSP (Content Security Policy) 헤더
- HSTS 헤더 (배포 인프라에서 설정)

### A06: Vulnerable and Outdated Components

**구현**:
- `/dependency-check` 스킬: 새 의존성 추가 시 호환성 웹검색 후 도입
- `bundles/spring.md`: 검증된 호환 버전 테이블 유지

**Phase 5.5 추가**:
- GitHub Dependabot: `.github/dependabot.yml` — gradle, npm, pip, github-actions 주간 스캔 + 자동 PR

**미구현**:
- SBOM (Software Bill of Materials) 생성

### A07: Identification and Authentication Failures

**구현**:
- 로그인 실패 5회 → 15분 계정 잠금 (`UserDomainService.recordFailedLogin`)
- 에러 메시지 통일: "이메일 또는 비밀번호가 올바르지 않습니다" (사용자 열거 방지)
- Refresh Token Rotation: 재사용 감지 시 전체 세션 폐기
- Access Token 블랙리스트: 로그아웃 시 Redis에 jti 등록
- 비밀번호 정책: 8자+, 영문+숫자+특수문자 (Password Value Object)

**Phase 5.5 추가**:
- Rate Limiting (Bucket4j in-memory token bucket):
  - auth (login, register): 10 req/min per IP
  - api: 100 req/min per user
  - search: 60 req/min per IP
  - write: 30 req/min per user
  - 429 Too Many Requests + Retry-After 헤더 반환

**미구현**:
- MFA (Multi-Factor Authentication)

### A08: Software and Data Integrity Failures

**구현**:
- JWT RS256 서명: private key 없이 토큰 위조 불가
- Flyway: DB 스키마 변경을 마이그레이션 파일로 관리 (직접 DDL 금지)

### A09: Security Logging and Monitoring Failures

**구현**:
- CorrelationIdFilter: 모든 요청에 X-Request-Id 부여 → 로그 추적
- 구조화 로깅: logstash-logback-encoder (JSON 포맷, prod)
- 감사 로그: refresh_token_logs 테이블 (ISSUED, USED, REVOKED, THEFT_DETECTED)
- 인증 실패: WARN 레벨 로깅 (BusinessException handler)
- 토큰 도난 감지: WARN 레벨 + 전체 세션 폐기

**미구현**:
- 보안 이벤트 알림 (Slack/이메일)
- 로그 중앙화 (ELK/CloudWatch)

### A10: Server-Side Request Forgery (SSRF)

**현재 해당 없음**: 서버가 사용자 입력 URL을 기반으로 외부 요청을 하지 않음.
OAuth2 콜백은 Spring Security가 등록된 provider URI로만 요청.

## 수동 테스트 체크리스트

### 인증 플로우
- [ ] 이메일 회원가입 → 로그인 → 토큰 갱신 → 로그아웃
- [ ] 카카오 로그인 → 프로필 수정 → 로그아웃 → 재로그인
- [ ] 구글 로그인 → 프로필 확인

### 보안 검증
- [ ] 로그아웃 후 이전 Access Token으로 요청 → 401 응답
- [ ] 5회 로그인 실패 → 계정 잠금 → 15분 후 해제
- [ ] 이미 사용된 Refresh Token 재사용 → 전체 세션 무효화
- [ ] 브라우저 DevTools > Application > Cookies에서 httpOnly 플래그 확인
- [ ] 다른 origin에서 API 호출 → CORS 차단 확인

### API 포맷 검증
- [ ] 성공 응답: `{ "success": true, "data": {...} }` 포맷 준수
- [ ] 에러 응답: `{ "success": false, "error": { "code": "AU-004", "message": "..." } }` 포맷 준수
- [ ] Correlation ID가 응답 헤더 X-Request-Id에 포함
