# Context Notes
Plan: /Users/laze/.claude/plans/iridescent-orbiting-hamster.md

## 주요 결정사항

### BaseEntity<ID> 제네릭화
- 선택: `abstract class BaseEntity<ID>(val id: ID, ...)`
- 이유: User=UUID, 향후 Long도 가능. Type erasure는 JPA adapter 분리 덕에 문제 없음
- 대안 기각: UuidBaseEntity 별도 생성 (유연성 부족), 전면 UUID (불필요한 강제)

### 의존성 버전 결정 (2026-04-01 웹 검색 기반)
- JJWT 0.13.0: Maven Central 최신 GA, Java 25 호환 확인
- Flyway: `spring-boot-starter-flyway` (BOM) 사용 — SB4에서 flyway-core만으로 auto-config 안됨
- flyway-database-postgresql: BOM 관리, SB4 필수 분리 모듈
- Bouncy Castle 1.83: Java 25 KDF API 공식 지원 (2025-12 릴리스)
- Testcontainers 2.0.4: SB4 호환, **artifact명 prefix 변경** (postgresql→testcontainers-postgresql)
- com.redis:testcontainers-redis 2.2.4: Redis TC 전용 모듈

## 기술 선택 근거
- RS256 비대칭키: 서비스 확장 시 public key만 배포하여 토큰 검증 가능
- JJWT (vs spring-security-oauth2-resource-server): 커스텀 JWT 생성 필요, 세밀한 제어

## 제약사항
- ArchUnit: domain 패키지에 Spring/JPA 의존 금지
- Spring Boot 4: autoconfigure 패키지명 변경됨 (테스트 exclude 시 주의)
- Testcontainers 2.0: JUnit 4 지원 제거, 모듈명 prefix 변경

## 관련 자료
- Flyway SB4 설정: https://pranavkhodanpur.medium.com/flyway-migrations-in-spring-boot-4-x
- Bouncy Castle 1.83 릴리스: https://github.com/bcgit/bc-java/discussions/2207
- Testcontainers 2.0 릴리스: https://github.com/testcontainers/testcontainers-java/releases

## 특이사항

### MockK + @JvmInline value class 호환 문제
- `any()` 매처가 value class의 init 검증 통과 못함 (빈 문자열로 인스턴스 생성)
- 해결: 테스트에서 명시적 값 사용 (`Email.of("test@example.com")` 등)

### TokenIssuer 공통 컴포넌트 추출
- 토큰 발급 로직이 Register, Login, Social, Refresh 4개 서비스에서 반복
- `TokenIssuer` @Component로 추출하여 재사용

### AiCraftHubApplicationTest context loading
- Auth 모듈이 인프라(DB, Redis)에 의존하므로 context loading 테스트에서 제외
- 해결: `@ComponentScan(basePackages = ["com.aicrafthub.common"])` 으로 common만 스캔
- auth 모듈의 통합 테스트는 Testcontainers로 별도 수행

### SecurityConfig → auth adapter로 이동
- 선택: `common/adapter/inbound/web/SecurityConfig.kt` → `auth/adapter/config/SecurityConfig.kt`
- 이유: SecurityConfig가 JwtAuthenticationFilter(auth 모듈)에 의존하므로 common에 있으면 순환 의존
- ArchUnit 위반 방지: common → auth 의존 금지 원칙

