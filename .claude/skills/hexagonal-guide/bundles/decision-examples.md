# 판단 사례 Q&A

실제 프로젝트에서 발생한 구조 판단 사례.

## Q: SecurityConfig는 어디에 둬야 하나?

**A: 의존하는 모듈의 adapter/config/에 둔다.**

SecurityConfig가 `JwtAuthenticationFilter`(auth 모듈)에 의존하므로 auth의 adapter에 둔다.
common에 두면 common → auth 의존이 생겨서 모듈 경계가 깨진다.

```
✅ auth/adapter/config/SecurityConfig.kt
❌ common/adapter/inbound/web/SecurityConfig.kt
```

## Q: 한 줄짜리 Exception을 각각 파일로 만들어야 하나?

**A: Kotlin convention에 따른다.**

- 관련 exception이 3개 이하면 하나의 파일(`Exceptions.kt`)에 모아도 된다
- 4개 이상이면 파일 분리가 가독성에 유리
- 현재 auth 모듈은 6개이므로 파일 분리가 적절

## Q: UserDomainService에 @Service를 붙여도 되나?

**A: 안 된다. ArchUnit이 domain에서 Spring 의존을 금지한다.**

domain 서비스는 adapter/config/에서 `@Bean`으로 등록한다:

```kotlin
// adapter/config/AuthDomainConfig.kt
@Configuration
class AuthDomainConfig {
    @Bean
    fun userDomainService(): UserDomainService = UserDomainService()
}
```

## Q: application/dto/와 adapter/inbound/web/dto/ 차이가 뭔가?

**A: 레이어 경계별 데이터 형태가 다르다.**

| DTO | 위치 | 역할 | 예시 |
|-----|------|------|------|
| Request/Response | adapter/inbound/web/dto/ | HTTP JSON 형태 + Bean Validation | `@field:NotBlank val email: String` |
| Command/Result | application/dto/ | 유스케이스 입출력. 검증 없는 raw data | `data class RegisterCommand(val email: String)` |

Controller가 `LoginRequest`를 받아서 `LoginCommand`로 변환하고, Service에 전달한다.
이 변환이 귀찮아 보여도, Controller의 관심사(HTTP 검증)와 Service의 관심사(비즈니스 로직)를 분리한다.

## Q: Outbound Port를 domain에 두는 프로젝트도 있던데?

**A: 두 가지 관례가 있다. 우리는 application에 둔다.**

| 관례 | Port 위치 | 프로젝트 |
|------|----------|---------|
| DDD 순수파 | domain/ | 도메인이 계약을 소유 |
| Clean Architecture파 | application/ | 유스케이스가 계약을 소유 |

우리 프로젝트는 Clean Architecture 관례를 따른다:
- Port는 UseCase 구현이 필요로 하는 "능력"을 정의
- UseCase가 있는 application 레이어가 Port를 소유하는 게 자연스러움
- domain은 순수 비즈니스 객체와 규칙만 갖는다
