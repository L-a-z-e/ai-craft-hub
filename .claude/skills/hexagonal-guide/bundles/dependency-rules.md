# 의존 규칙 + 안티패턴

## 의존 방향 규칙

```
            ┌─────────────────────────────────────┐
            │  의존 방향: 항상 안쪽을 향한다         │
            │                                       │
            │  adapter → application → domain       │
            │  (밖)       (중간)        (안)         │
            │                                       │
            │  ✅ adapter가 application을 안다       │
            │  ✅ application이 domain을 안다        │
            │  ❌ domain이 application을 안다        │
            │  ❌ application이 adapter를 안다       │
            └─────────────────────────────────────┘
```

### ArchUnit으로 강제하는 규칙

```kotlin
// domain은 adapter, application에 의존 금지
noClasses().that().resideInAPackage("..domain..")
    .should().dependOnClassesThat().resideInAPackage("..adapter..")

// domain은 Spring, JPA 어노테이션 사용 금지
noClasses().that().resideInAPackage("..domain..")
    .should().dependOnClassesThat().resideInAPackage("org.springframework..")

// 모듈 간 직접 의존 금지
noClasses().that().resideInAPackage("com.aicrafthub.auth..")
    .should().dependOnClassesThat().resideInAPackage("com.aicrafthub.craft..")
```

## 안티패턴 체크리스트

### ❌ 1. Domain에 프레임워크 어노테이션

```kotlin
// 나쁨 — domain/model/User.kt
@Entity  // JPA 어노테이션이 domain에!
@Table(name = "users")
class User(
    @Id val id: UUID,
    @Column val email: String,
)

// 좋음 — domain은 순수 Kotlin
class User(
    id: UserId,
    val email: Email,
) : BaseEntity<UserId>(id)

// JPA 어노테이션은 adapter에
// adapter/outbound/persistence/UserJpaEntity.kt
@Entity @Table(name = "users")
class UserJpaEntity(...)
```

### ❌ 2. Application에서 JPA Repository 직접 사용

```kotlin
// 나쁨 — application/service/RegisterService.kt
class RegisterService(
    private val userJpaRepository: UserJpaRepository,  // JPA 구현체 직접!
)

// 좋음 — Port(인터페이스)만 의존
class RegisterService(
    private val userRepository: UserRepository,  // 인터페이스
)
```

### ❌ 3. Adapter에서 비즈니스 로직 수행

```kotlin
// 나쁨 — adapter/inbound/web/AuthController.kt
@PostMapping("/register")
fun register(request: RegisterRequest) {
    if (userRepository.existsByEmail(request.email)) {  // 비즈니스 판단이 Controller에!
        throw DuplicateEmailException()
    }
    // ...
}

// 좋음 — Controller는 변환 + 위임만
@PostMapping("/register")
fun register(request: RegisterRequest): ApiResponse<TokenResponse> {
    val result = registerUseCase.register(RegisterCommand(...))  // UseCase에 위임
    return ApiResponse.success(TokenResponse.from(result))
}
```

### ❌ 4. common 모듈이 도메인 모듈에 의존

```kotlin
// 나쁨 — common/SecurityConfig.kt
class SecurityConfig(
    private val jwtFilter: JwtAuthenticationFilter,  // auth 모듈 의존!
)

// 좋음 — auth에 의존하는 설정은 auth adapter로 이동
// auth/adapter/config/SecurityConfig.kt
class SecurityConfig(
    private val jwtFilter: JwtAuthenticationFilter,  // 같은 모듈 내
)
```

### ❌ 5. 빈 스캐폴딩 디렉토리 미리 생성

```
// 나쁨 — 아직 만들지도 않은 모듈의 빈 패키지
craft/adapter/inbound/web/     (비어있음)
craft/adapter/outbound/persistence/  (비어있음)
craft/application/port/in/     (비어있음, 게다가 Kotlin 예약어)
craft/domain/model/            (비어있음)

// 좋음 — 해당 모듈 작업 시작 시 필요한 패키지만 생성
```

## 모듈 간 통신

모듈 간 데이터가 필요하면 직접 참조하지 않고 Inbound Port를 통한다:

```
market 모듈이 사용자 정보 필요
  ❌ market → auth.adapter.outbound.persistence.UserJpaRepository 직접 참조
  ❌ market → auth.domain.model.User 직접 참조
  ✅ market → auth.application.port.inbound.GetUserUseCase 호출
```

## 참조

- [Hexagonal Architecture Best Practices for Spring Boot](https://medium.com/but-it-works-on-my-machine/hexagonal-architecture-best-practices-for-spring-boot-developers-6dd2a60602c3)
- [Hexagonal Architecture with Spring Boot](https://www.arhohuttunen.com/hexagonal-architecture-spring-boot/)
- [How to do the package structure in Ports and Adapters](https://tbuss.de/posts/2023/9-how-to-do-the-package-structure-in-a-ports-and-adapter-architecture/)
- [Hexagonal Architecture, DDD, and Spring | Baeldung](https://www.baeldung.com/hexagonal-architecture-ddd-spring)
