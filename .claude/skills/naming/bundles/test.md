# 테스트 Naming 규칙

## 테스트 클래스

```
{대상 클래스}Test
```

```kotlin
class UserTest              // User 도메인 모델 테스트
class RegisterServiceTest   // RegisterService 유스케이스 테스트
class EmailTest             // Email Value Object 테스트
class AuthControllerTest    // AuthController 통합 테스트
```

## 테스트 함수

### 패턴: `should_{기대결과}_when_{조건}`

백틱으로 감싸서 가독성을 높인다:

```kotlin
@Test
fun `should_register_when_validInput`()

@Test
fun `should_throw_when_duplicateEmail`()

@Test
fun `should_lock_when_failCountReachesMax`()

@Test
fun `should_returnProfile_when_userExists`()
```

### 규칙

| 규칙 | 예시 |
|------|------|
| `should_`로 시작 | 기대하는 결과를 먼저 |
| `_when_`으로 조건 구분 | 어떤 상황에서 그 결과가 나오는지 |
| camelCase | 백틱 안에서도 일관되게 |
| 한 테스트 = 한 검증 | 여러 assert 가능하지만 하나의 시나리오 |

### ❌ 나쁜 예시

```kotlin
fun `test register`()                    // "test" 접두사 불필요
fun `회원가입 테스트`()                    // 한국어 — 실행 환경 호환성 문제
fun `register works`()                   // 모호 — 뭐가 어떻게 works?
fun testRegisterWithValidInput()         // 백틱 미사용 + test 접두사
```

## 테스트 구조: @Nested

관련 테스트를 그룹핑:

```kotlin
@DisplayName("User Aggregate Root")
class UserTest {

    @Nested
    @DisplayName("이메일 사용자 생성")
    inner class CreateEmailUser {
        @Test
        fun `should_create_when_validInput`()
        @Test
        fun `should_throw_when_emailProvider`()
    }

    @Nested
    @DisplayName("로그인 실패 관리")
    inner class LoginFailManagement {
        @Test
        fun `should_increment_when_failedLogin`()
        @Test
        fun `should_lock_when_lockCalled`()
    }
}
```

### @DisplayName

- 클래스: 한국어 허용 (테스트 리포트 가독성)
- 함수: 코드 내 백틱 이름으로 충분하므로 생략 가능

## 테스트 헬퍼 함수

```kotlin
// 테스트 데이터 생성 — create 접두사
private fun createTestUser(
    loginFailCount: Int = 0,
    lockedUntil: Instant? = null,
): User = User(...)

// Mock 결과 생성 — mock 접두사
private fun mockAuthResult(): AuthResult = AuthResult(...)
```
