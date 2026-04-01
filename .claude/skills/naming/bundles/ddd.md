# DDD 전술 패턴 Naming

도메인 모델링 시 사용하는 네이밍 규칙.

## 핵심 원칙: 유비쿼터스 언어 (Ubiquitous Language)

코드의 이름은 도메인 전문가와 개발자가 공유하는 언어에서 가져온다.
기술 용어가 아니라 비즈니스 용어를 쓴다.

```
✅ User, Craft, Review, Listing    ← 비즈니스 용어
❌ UserData, CraftModel, ReviewObj ← 기술 용어
```

## Entity

- **명사**, 단수형
- 해당 도메인의 핵심 개념을 직접 표현
- 접미사 금지 (`Entity`, `Model`, `Object`)

```kotlin
class User(...)     // ✅
class Craft(...)    // ✅
class UserEntity    // ❌ — 이건 JPA Entity 이름 (Adapter용)
class UserModel     // ❌
```

## Value Object

- **명사**, 감싸는 값의 도메인 의미
- 기술적 의미가 아닌 비즈니스 의미를 담는다

```kotlin
value class Email(val value: String)          // ✅ "이메일 주소"
value class UserId(val value: UUID)           // ✅ "사용자 식별자"
value class Money(val amount: BigDecimal)     // ✅ "금액"

value class EmailString(val value: String)    // ❌ 기술 접미사
value class UUIDWrapper(val value: UUID)      // ❌ 기술 설명
```

## Aggregate Root

- Entity와 동일한 네이밍
- Aggregate 경계는 패키지로 표현하지 이름으로 표현하지 않는다

```kotlin
// auth 모듈의 Aggregate Root
class User(...)

// craft 모듈의 Aggregate Root  
class Craft(...)

// 절대 이렇게 안 함:
class UserAggregate(...)     // ❌
class UserAggregateRoot(...) // ❌
```

## Command

- **동사 + 명사** 또는 **동사형**
- 시스템에 "이것을 해달라"는 의도를 표현

```kotlin
data class RegisterCommand(...)       // ✅ "회원가입 해달라"
data class UpdateProfileCommand(...)  // ✅ "프로필 수정 해달라"
data class LoginCommand(...)          // ✅ "로그인 해달라"

data class UserRegistration(...)      // ❌ 명사형 — 요청인지 결과인지 모호
```

## Domain Event

- **과거형** — 이미 발생한 일
- `{Aggregate}{과거분사}` 패턴

```kotlin
class UserRegistered(...)         // ✅ "사용자가 등록되었다"
class CraftPublished(...)         // ✅ "크래프트가 발행되었다"
class ReviewSubmitted(...)        // ✅ "리뷰가 제출되었다"

class UserRegisterEvent(...)      // ❌ Event 접미사 불필요
class RegisterUser(...)           // ❌ 현재형 — Command와 혼동
```

## Exception

- `{규칙위반 설명}Exception`
- 비즈니스 규칙 위반을 명확히 설명

```kotlin
class DuplicateEmailException     // ✅ "이메일이 중복이다"
class AccountLockedException      // ✅ "계정이 잠겼다"
class InvalidPasswordException    // ✅ "비밀번호가 유효하지 않다"

class EmailException              // ❌ 모호
class BadRequestException         // ❌ HTTP 용어 — 도메인 아님
class Error409                    // ❌ 기술 코드
```

## Domain Service

- `{도메인 명사}DomainService`
- `DomainService` 접미사로 Application Service와 구분

```kotlin
class UserDomainService           // ✅ — 사용자 관련 도메인 규칙
class PricingDomainService        // ✅ — 가격 계산 도메인 규칙

class UserService                 // ❌ — Application의 UseCase 구현과 혼동
class UserHelper                  // ❌ — Helper 금지
```
