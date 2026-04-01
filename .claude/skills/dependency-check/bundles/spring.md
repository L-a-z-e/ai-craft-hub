# Spring Boot 의존성 추가 체크리스트

## 확인 파일
- `server/build.gradle.kts` — 의존성 및 플러그인 정의
- `server/gradle/libs.versions.toml` — 버전 카탈로그 (있을 경우)
- `.claude/rules/tech-stack.md` — 현재 스택 버전

## 호환성 체크리스트

### 필수 확인 항목
1. **Spring Boot 메이저 버전 전용 라인 존재 여부**
   - Spring Boot 3용과 4용이 분리된 라이브러리가 많음
   - 예: springdoc-openapi 2.x = SB3, 3.x = SB4
2. **Kotlin 버전 호환**
   - Kotlin compiler 버전과 라이브러리 빌드 버전 일치 확인
   - 예: detekt 1.23.x는 Kotlin 2.0 기반 → Kotlin 2.3과 비호환
3. **Java class file version 지원**
   - Java 25 = class file major version 69
   - bytecode 분석 도구(JaCoCo, ASM 등)는 새 Java 버전 지원이 늦음
4. **Gradle 플러그인 호환**
   - Gradle 9.x와의 호환 확인 (Gradle 8→9에서 깨지는 플러그인 있음)

### 검색 쿼리 패턴
```
{라이브러리명} Spring Boot 4 compatibility
{라이브러리명} Kotlin 2.3 support
{라이브러리명} Java 25 class file version 69
{라이브러리명} latest version {현재년도}
```

### 확인 소스 (우선순위)
1. GitHub releases 페이지 → 빌드 대상 버전 명시
2. 공식 compatibility table (있으면)
3. GitHub issues → "{라이브러리} + {Spring Boot 4}" 검색
4. Maven Central → 최신 GA 버전 확인

## Spring Boot 4 알려진 주의사항

### autoconfigure 패키지 변경
Spring Boot 4에서 autoconfigure 모듈이 세분화됨. 테스트에서 exclude 시 새 패키지명 사용 필수:

| Spring Boot 3 | Spring Boot 4 |
|---------------|---------------|
| `o.s.b.autoconfigure.jdbc.DataSourceAutoConfiguration` | `o.s.b.jdbc.autoconfigure.DataSourceAutoConfiguration` |
| `o.s.b.autoconfigure.orm.jpa.HibernateJpaAutoConfiguration` | `o.s.b.hibernate.autoconfigure.HibernateJpaAutoConfiguration` |
| `o.s.b.autoconfigure.security.oauth2.client.servlet.OAuth2ClientAutoConfiguration` | `o.s.b.security.oauth2.client.autoconfigure.OAuth2ClientAutoConfiguration` |

### 이미 검증된 호환 버전 (2026-04-01 기준)

| 라이브러리 | 호환 버전 | 비호환 버전 | 비고 |
|-----------|----------|------------|------|
| springdoc-openapi | **3.0.1** | 2.8.x | 2.x는 SB3 전용, 3.x가 SB4 전용 |
| ktlint-gradle | **14.2.0** (engine 1.6.0) | — | Kotlin 2.3.20 정상 |
| detekt | — | 1.23.8 | Kotlin 2.0.21 기반, 2.3.20 비호환. 2.0.0-alpha.2만 지원 |
| JaCoCo | **0.8.14** | 0.8.12 | 0.8.12는 Java 25 class file v69 미지원 |
| ArchUnit | **1.4.1** | — | Java 25 정상 |
| MockK | **1.13.16** | — | 정상 |
| logstash-logback-encoder | **9.0** | — | 정상 |
| micrometer-registry-prometheus | BOM 관리 | — | SB4 BOM에서 자동 해결 |
| JJWT | **0.13.0** (api/impl/jackson) | — | Java 25 호환, RS256 지원 |
| Flyway | **BOM 관리** | flyway-core 단독 | SB4는 `spring-boot-starter-flyway` 필수 (auto-config 변경) |
| flyway-database-postgresql | **BOM 관리** | — | Flyway 10+에서 DB별 모듈 분리 필수, PG18 지원 |
| spring-boot-starter-data-redis | **BOM 관리** | — | SB4 BOM에서 자동 해결 |
| Bouncy Castle | **1.83** (bcprov-jdk18on) | — | Java 25 KDF API 공식 지원 (2025-12 릴리스) |
| Testcontainers | **2.0.4** | 1.x | TC 2.0에서 artifact명 prefix 변경: `testcontainers-postgresql`, `testcontainers-junit-jupiter` |
| testcontainers-redis | **2.2.4** (com.redis) | — | Redis 전용 TC 모듈, SB4 호환 |

### SB4 Context Test 설정 가이드

모듈이 인프라(DB, Redis, OAuth2)에 의존할 때, `@SpringBootTest` context loading 테스트에서 제외하는 방법:

**방법 1: 문자열 기반 autoconfigure 제외 (권장)**
- `@TestPropertySource`로 문자열 클래스명 사용 — SB4 autoconfigure 클래스를 직접 import 불가
- `@EnableAutoConfiguration(exclude = [...])` 클래스 참조는 SB4에서 패키지 이동으로 컴파일 실패

**방법 2: @ComponentScan 범위 제한**
- `@ComponentScan(basePackages = ["com.aicrafthub.common"])` 으로 특정 패키지만 스캔
- 별도 `@Configuration` 클래스 + `classes = [TestConfig::class]` 조합

**SB4 autoconfigure 제외 목록 (문자열)**
```
org.springframework.boot.jdbc.autoconfigure.DataSourceAutoConfiguration
org.springframework.boot.hibernate.autoconfigure.HibernateJpaAutoConfiguration
org.springframework.boot.data.jpa.autoconfigure.DataJpaRepositoriesAutoConfiguration
org.springframework.boot.security.oauth2.client.autoconfigure.OAuth2ClientAutoConfiguration
org.springframework.boot.data.redis.autoconfigure.RedisAutoConfiguration
org.springframework.boot.data.redis.autoconfigure.RedisRepositoriesAutoConfiguration
org.springframework.boot.flyway.autoconfigure.FlywayAutoConfiguration
```

**주의**: SB3→SB4 패키지 변경 매핑은 "autoconfigure 패키지 변경" 섹션 참조

### Kotlin 예약어 패키지명 문제
- `adapter/in/` → `in`은 Kotlin 예약어, ktlint가 백틱 패키지명 거부
- 해결: `adapter/inbound/`, `adapter/outbound/` 사용
