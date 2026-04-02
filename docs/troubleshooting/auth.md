# Auth 트러블슈팅

## 로그인 관련

### 로그인 시 401 응답
1. 이메일/비밀번호 확인
2. 계정 잠금 여부 확인 (`AU-007` 에러코드 → 15분 대기)
3. 소셜 로그인 사용자가 이메일 로그인 시도 → passwordHash가 null → `AU-004` 반환

### OAuth2 로그인 실패
1. 카카오/구글 client-id, client-secret 환경변수 확인
2. redirect-uri가 OAuth 앱 설정과 일치하는지 확인
3. 카카오: `provider.kakao.*` 설정이 application.yml에 있는지 확인 (커스텀 provider 필수)

### 계정 잠금 해제 안 됨
- `locked_until` 컬럼이 현재 시각 이전인지 확인
- 시간대 차이: 서버는 UTC, 클라이언트는 KST → 15분 차이가 아닌 것처럼 보일 수 있음

## 토큰 관련

### Access Token 만료 → 401
- Cookie `access_token`의 Max-Age=900초(15분)
- 프론트엔드에서 `/api/v1/auth/refresh` 호출로 갱신
- Refresh Token도 만료(7일)면 재로그인 필요

### 로그아웃 후에도 API 접근 가능
- Access Token 블랙리스트 확인: Redis에 `auth:blacklist:{jti}` 키 존재 여부
- 블랙리스트 TTL이 Access Token 남은 만료 시간보다 짧으면 안 됨

### "Invalid token" 에러 (AU-003)
1. JWT 서명 검증 실패 → RSA 키 쌍 확인 (서버 재시작 시 키 재생성됨 — dev 한정)
2. JWT 만료 → `exp` claim 확인
3. JWT 형식 오류 → Base64 디코딩해서 payload 확인

## 인프라 관련

### Redis 연결 실패
- `docker-compose up -d redis` 로 Redis 실행 확인
- `spring.data.redis.host/port` 설정 확인
- `redis-cli ping` → PONG 응답 확인

### Flyway 마이그레이션 실패
- PostgreSQL 실행 확인: `docker-compose up -d postgres`
- `spring.flyway.enabled=true` 확인
- 이미 적용된 마이그레이션과 파일 해시 불일치 → `flyway_schema_history` 테이블 확인
