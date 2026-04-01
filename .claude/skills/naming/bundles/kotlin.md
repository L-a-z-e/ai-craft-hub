# Kotlin Naming 규칙

Kotlin 공식 스타일 가이드 + 프로젝트 컨벤션.

## 패키지

```
com.aicrafthub.{module}.{layer}.{sublayer}
```

- 전부 소문자, 밑줄 없음
- 여러 단어는 그냥 붙이거나 camelCase: `com.aicrafthub.auth.adapter.outbound`
- Kotlin 예약어 금지: `in`, `out`, `is`, `as`, `fun`, `val`, `var`, `when`

## 클래스 / 인터페이스

| 종류 | 규칙 | 예시 |
|------|------|------|
| 일반 클래스 | PascalCase, 명사 | `User`, `TokenIssuer` |
| 인터페이스 | PascalCase, 명사/형용사 | `UserRepository`, `Serializable` |
| 추상 클래스 | PascalCase, `Abstract` 접두사 금지 | `BaseEntity` (✅), `AbstractEntity` (❌) |
| data class | PascalCase, 명사 | `RegisterCommand`, `AuthResult` |
| value class | PascalCase, 감싸는 값의 도메인 의미 | `Email`, `UserId`, `Password` |
| enum | PascalCase, 단수형 | `Provider`, `TokenAction` |
| enum 값 | UPPER_SNAKE_CASE | `KAKAO`, `THEFT_DETECTED` |
| object | PascalCase | `DateUtils` (단, 가능하면 확장함수 선호) |

## 함수

| 종류 | 규칙 | 예시 |
|------|------|------|
| 일반 함수 | camelCase, 동사로 시작 | `register()`, `findByEmail()`, `validateNotLocked()` |
| Boolean 반환 | `is`/`has`/`can` 접두사 | `isLocked()`, `hasPermission()`, `canRetry()` |
| 팩토리 함수 | `create`/`of`/`from` | `User.createEmailUser()`, `Email.of()`, `UserId.from()` |
| 변환 함수 | `to` 접두사 | `toDomain()`, `toJpaEntity()`, `toResponse()` |
| 확장 함수 | 수신 타입에 자연스러운 동사 | `String.toEmail()`, `User.toJpaEntity()` |

## 변수 / 프로퍼티

| 종류 | 규칙 | 예시 |
|------|------|------|
| 일반 변수 | camelCase | `savedUser`, `accessToken` |
| Boolean | `is`/`has`/`can` 접두사 | `isValid`, `hasExpired` |
| 상수 | UPPER_SNAKE_CASE (companion object 내 `const val`) | `MAX_LOGIN_ATTEMPTS`, `LOCK_DURATION` |
| private 프로퍼티 | camelCase, 밑줄 접두사 금지 | `log` (✅), `_log` (❌) |
| 컬렉션 | 복수형 | `users`, `domains`, `tokens` |

## 파일

| 종류 | 규칙 | 예시 |
|------|------|------|
| 단일 클래스/인터페이스 | 클래스명과 동일 | `User.kt`, `RegisterUseCase.kt` |
| 여러 관련 클래스 | 내용을 설명하는 명사 | `AuthCommand.kt` (3개 Command 포함) |
| 확장 함수 모음 | 수신 타입 + `Extensions` | `StringExtensions.kt` |
| 최상위 함수 모음 | 기능 설명 | `UserMapper.kt` |

## 약어 처리

```kotlin
// 2글자: 전부 대문자
val ioStream: IOStream
val userId: UserId     // ID가 아니라 Id? → UUID 기반이면 Id 허용

// 3글자 이상: 첫 글자만 대문자
val xmlParser: XmlParser
val httpClient: HttpClient
val urlPath: String

// 예외: DTO, API 등 업계 표준은 대문자 허용
data class ApiResponse
data class TokenResponse  // Response는 약어가 아님
```

## 참조
- [Kotlin 공식 코딩 컨벤션](https://kotlinlang.org/docs/coding-conventions.html)
- [Android Kotlin 스타일 가이드](https://developer.android.com/kotlin/style-guide)
