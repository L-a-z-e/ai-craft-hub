# Hexagonal 구성요소 Naming

각 레이어의 클래스명 패턴.

## Domain Layer

| 구성요소 | 네이밍 패턴 | 예시 | 금지 |
|----------|-----------|------|------|
| Aggregate Root | `{도메인 명사}` | `User`, `Craft` | `UserEntity` (❌ Entity 접미사는 JPA용) |
| Value Object | `{도메인 의미}` | `Email`, `UserId`, `Nickname` | `EmailVO` (❌) |
| Domain Service | `{도메인 명사}DomainService` | `UserDomainService` | `UserService` (❌ Application과 혼동) |
| Domain Exception | `{규칙위반 설명}Exception` | `DuplicateEmailException` | `EmailError` (❌) |
| Domain Event | `{과거형 동사}` | `UserRegistered`, `CraftPublished` | `UserRegisterEvent` (❌ 중복) |
| Enum | `{도메인 의미}` (단수) | `Provider`, `TokenAction` | `Providers` (❌ 복수) |

## Application Layer

| 구성요소 | 네이밍 패턴 | 예시 | 금지 |
|----------|-----------|------|------|
| Inbound Port | `{동작}UseCase` | `RegisterUseCase`, `ProfileUseCase` | `IRegisterService` (❌ I 접두사) |
| Outbound Port | `{능력}` (의도 기반) | `UserRepository`, `TokenProvider`, `PasswordEncoder` | `JpaUserRepository` (❌ 기술 노출) |
| Command DTO | `{동작}Command` | `RegisterCommand`, `LoginCommand` | `RegisterRequest` (❌ 웹 DTO와 혼동) |
| Result DTO | `{명사}Result` 또는 `{명사}` | `AuthResult`, `UserProfile` | `RegisterResponse` (❌) |
| UseCase 구현 | `{동작}Service` | `RegisterService`, `EmailLoginService` | `RegisterServiceImpl` (❌ Impl 접미사) |
| 공통 컴포넌트 | `{역할}` | `TokenIssuer` | `TokenHelper` (❌ Helper 금지) |

### Outbound Port 네이밍 원칙: "의도 기반, 기술 무관"

```
✅ UserRepository        — "사용자를 저장/조회한다" (의도)
❌ JpaUserRepository     — "JPA로 사용자를 저장한다" (기술)
❌ UserPersistencePort   — "Port" 접미사 불필요

✅ TokenProvider         — "토큰을 제공한다" (의도)
❌ JwtTokenProvider      — 이건 Adapter 이름

✅ PasswordEncoder       — "비밀번호를 암호화한다" (의도)
❌ BcryptEncoder         — 이건 Adapter 이름
```

## Adapter Layer

| 구성요소 | 네이밍 패턴 | 예시 | 금지 |
|----------|-----------|------|------|
| Controller | `{도메인}Controller` | `AuthController`, `UserController` | `AuthApi` (❌) |
| Web DTO | `{동작}Request` / `{명사}Response` | `LoginRequest`, `TokenResponse` | `LoginDTO` (❌) |
| JPA Entity | `{도메인}JpaEntity` | `UserJpaEntity` | `UserEntity` (❌ Domain과 혼동) |
| JPA Repository | `{도메인}JpaRepository` | `UserJpaRepository` | `UserRepository` (❌ Port와 충돌) |
| Port Adapter | `{도메인}{Port명}Adapter` 또는 `{기술}{Port명}Adapter` | `UserRepositoryAdapter`, `BcryptPasswordEncoderAdapter` | `UserRepositoryImpl` (❌) |
| Mapper | `{도메인}Mapper` (확장함수) | `UserMapper.kt` → `toDomain()`, `toJpaEntity()` | `UserConverter` (❌) |
| Filter | `{역할}Filter` | `JwtAuthenticationFilter` | `AuthFilter` (❌ 모호) |
| Config | `{모듈/역할}Config` | `SecurityConfig`, `AuthDomainConfig` | `Config` (❌ 모호) |
| Properties | `{기능}Properties` | `JwtProperties` | `JwtConfig` (❌ @Configuration과 혼동) |

### Adapter 네이밍의 핵심: "Port 이름 + 기술 힌트"

```
Port:    PasswordEncoder              ← 의도 기반 (기술 무관)
Adapter: BcryptPasswordEncoderAdapter ← 기술(Bcrypt) + Port명 + Adapter 접미사

Port:    TokenProvider
Adapter: JwtTokenProvider             ← 기술(Jwt) + Port명 (Adapter 생략도 허용)

Port:    UserRepository
Adapter: UserRepositoryAdapter        ← 기술이 1개면 기술명 생략 가능
```
