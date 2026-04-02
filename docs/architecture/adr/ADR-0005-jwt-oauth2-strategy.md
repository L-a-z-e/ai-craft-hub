# ADR-0005: JWT + OAuth2 인증 전략

- **상태**: Accepted
- **일자**: 2026-04-02
- **결정자**: L-a-z-e

## Context

AI Craft Hub는 도메인 전문가들이 하네스를 생성·거래하는 마켓플레이스이다. 인증 시스템은 다음 요구사항을 만족해야 한다:

1. 카카오/구글 소셜 로그인 + 이메일 회원가입
2. SPA(Next.js) + API 서버(Spring Boot) 분리 아키텍처
3. 향후 모바일 앱(Expo) 추가
4. 마이크로서비스 분리 가능성 (Phase 2+)
5. 보안: OWASP Top 10 대응

## Decision

### 1. JWT 토큰 저장: httpOnly Cookie

**선택**: httpOnly + Secure + SameSite=Lax 쿠키
**기각**: localStorage, sessionStorage, 메모리 단독

| 방식 | XSS 방어 | CSRF 방어 | 탭 간 공유 | 새로고침 유지 |
|------|---------|---------|----------|------------|
| httpOnly Cookie | ✅ JS 접근 불가 | SameSite로 방어 | ✅ | ✅ |
| localStorage | ❌ JS로 탈취 가능 | ✅ 자동 전송 안 함 | ✅ | ✅ |
| sessionStorage | ❌ JS로 탈취 가능 | ✅ | ❌ | ❌ |
| 메모리 단독 | ✅ | ✅ | ❌ | ❌ |

**기각 근거**:
- localStorage: XSS 1건이면 7일 유효한 Refresh Token 탈취 가능. [OWASP XSS Prevention](https://cheatsheetseries.owasp.org/cheatsheets/Cross-Site_Scripting_Prevention_Cheat_Sheet.html)에서 "never store sensitive data in browser storage" 권고.
- 메모리 단독: 새로고침 시 토큰 소멸 → UX 저하. Refresh Token으로 재발급은 가능하지만 매 페이지 로드마다 /refresh API 호출 → 서버 부하.

**트레이드오프**:
- httpOnly Cookie는 CSRF에 취약하지만 `SameSite=Lax` + API가 POST/PUT만 사용하므로 실질적 CSRF 위험이 매우 낮음
- Cookie Path 제한으로 Refresh Token 노출 최소화: `access_token` Path=/api, `refresh_token` Path=/api/v1/auth/refresh

**향후 시나리오**:
- 모바일 앱 추가 시: 모바일은 cookie 대신 Secure Storage 사용. API는 Authorization 헤더도 fallback으로 지원하므로 호환.

### 2. JWT 서명: RS256 (비대칭키)

**선택**: RS256 (RSA + SHA-256)
**기각**: HS256 (HMAC + SHA-256)

| | RS256 | HS256 |
|---|---|---|
| 키 관리 | 서명=private, 검증=public | 단일 shared secret |
| 서비스 확장 | public key만 배포 → 검증 가능 | secret 공유 필요 → 보안 위험 |
| 키 로테이션 | 무중단 가능 (new/old key 공존) | 전 서비스 동시 업데이트 필요 |
| 성능 | 느림 (ms 단위) | 빠름 |

**기각 근거 (HS256)**:
- Phase 2에서 AI 서비스(FastAPI)가 토큰 검증 필요 → shared secret 배포는 보안 위험. [Auth0 블로그](https://auth0.com/blog/rs256-vs-hs256-whats-the-difference/)에서 "RS256 for microservices" 명시적 권고.
- 키 로테이션 시 HS256은 모든 서비스 동시 재시작 필요 → 무중단 배포 불가.

**트레이드오프**:
- RS256 서명 시간이 HS256 대비 ~10배 느리지만, JWT 발급은 로그인/갱신 시에만 발생 (초당 수천 요청 수준이 아닌 한 무시 가능)
- RSA 키 쌍 관리 복잡성 증가 → dev에서 자동 생성 + prod에서 Secrets Manager로 해결

### 3. Refresh Token: Rotation (RTR) + Redis

**선택**: Refresh Token Rotation + Redis 주 저장소 + DB 감사 로그
**기각**: 단순 Refresh Token (고정), Session 기반

**RTR 선택 이유**:
- 고정 Refresh Token은 탈취 시 만료까지 무력화 불가
- RTR은 한번 사용된 토큰을 즉시 무효화 → 재사용 감지 시 전체 세션 폐기
- [IETF OAuth 2.0 Security Best Current Practice](https://datatracker.ietf.org/doc/html/draft-ietf-oauth-security-topics)에서 RTR 권고

**Redis 선택 이유**:
- TTL 기반 자동 만료 → 만료 토큰 수동 정리 불필요
- in-memory → 토큰 조회 O(1)
- Access Token 블랙리스트도 Redis SET으로 관리 → 인프라 통합

**향후 시나리오**:
- 사용자 급증 시: Redis Cluster로 수평 확장
- 도난 탐지: DB 감사 로그에서 USED 상태 토큰 재사용 패턴 분석 → 자동 전체 세션 폐기

### 4. 카카오 OAuth2: 커스텀 처리

**선택**: Spring Security OAuth2 Client + 커스텀 OAuth2UserService
**기각**: 카카오 SDK 직접 통합

카카오는 OpenID Connect를 지원하지 않으며, 사용자 정보 엔드포인트(`/v2/user/me`)의 JSON 구조가 비표준(중첩 객체: `kakao_account.profile.nickname`). Spring의 표준 OAuth2UserService로 처리 불가하여 `CustomOAuth2UserService` + `KakaoUserInfoExtractor`로 분리.

Google은 OIDC 표준을 따르므로 Spring 기본 처리로 충분.

## Consequences

### 긍정적
- XSS로 인한 토큰 탈취 위험 제거 (httpOnly)
- 서비스 확장 시 토큰 검증 인프라 비용 최소화 (RS256 public key)
- 토큰 도난 시 자동 감지 + 전체 세션 폐기 (RTR)

### 부정적
- Cookie 기반이므로 CORS `credentials: include` 필수 → 개발 환경 설정 복잡도 증가
- RSA 키 관리 필요 (dev: 자동 생성, prod: Secrets Manager)
- Refresh Token Path 제한으로 프론트엔드 API 호출 시 경로 의존성

## References

- [OWASP XSS Prevention Cheat Sheet](https://cheatsheetseries.owasp.org/cheatsheets/Cross-Site_Scripting_Prevention_Cheat_Sheet.html)
- [Auth0: RS256 vs HS256](https://auth0.com/blog/rs256-vs-hs256-whats-the-difference/)
- [JWT Storage: Cookies vs localStorage](https://stackinsight.dev/blog/jwt-storage-cookies-vs-localstorage-which-is-right-for-your-app/)
- [IETF OAuth 2.0 Security Best Current Practice](https://datatracker.ietf.org/doc/html/draft-ietf-oauth-security-topics)
- [SuperTokens: RS256 vs HS256](https://supertokens.com/blog/rs256-vs-hs256)
