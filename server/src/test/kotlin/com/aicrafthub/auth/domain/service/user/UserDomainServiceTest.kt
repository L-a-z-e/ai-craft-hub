package com.aicrafthub.auth.domain.service.user

import com.aicrafthub.auth.domain.exception.AccountLockedException
import com.aicrafthub.auth.domain.model.shared.Provider
import com.aicrafthub.auth.domain.model.user.Email
import com.aicrafthub.auth.domain.model.user.HashedPassword
import com.aicrafthub.auth.domain.model.user.Nickname
import com.aicrafthub.auth.domain.model.user.User
import com.aicrafthub.auth.domain.model.user.UserId
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import java.time.Instant

@DisplayName("UserDomainService")
class UserDomainServiceTest {
    private val service = UserDomainService()

    @Nested
    @DisplayName("잠금 상태 확인")
    inner class ValidateNotLocked {
        @Test
        fun `should_pass_when_notLocked`() {
            val user = createTestUser()
            assertDoesNotThrow { service.validateNotLocked(user) }
        }

        @Test
        fun `should_throw_when_locked`() {
            val user = createTestUser(lockedUntil = Instant.now().plusSeconds(600))
            assertThrows<AccountLockedException> { service.validateNotLocked(user) }
        }

        @Test
        fun `should_pass_when_lockExpired`() {
            val user = createTestUser(lockedUntil = Instant.now().minusSeconds(1))
            assertDoesNotThrow { service.validateNotLocked(user) }
        }
    }

    @Nested
    @DisplayName("로그인 실패 기록")
    inner class RecordFailedLogin {
        @Test
        fun `should_increment_when_failCountBelowMax`() {
            val user = createTestUser(loginFailCount = 2)
            val updated = service.recordFailedLogin(user)
            assertEquals(3, updated.loginFailCount)
            assertNull(updated.lockedUntil)
        }

        @Test
        fun `should_lock_when_failCountReachesMax`() {
            val user = createTestUser(loginFailCount = User.MAX_LOGIN_ATTEMPTS - 1)
            val updated = service.recordFailedLogin(user)
            assertEquals(User.MAX_LOGIN_ATTEMPTS, updated.loginFailCount)
            assertNotNull(updated.lockedUntil)
        }
    }

    @Nested
    @DisplayName("로그인 성공 기록")
    inner class RecordSuccessfulLogin {
        @Test
        fun `should_reset_when_hadFailures`() {
            val user = createTestUser(loginFailCount = 3)
            val updated = service.recordSuccessfulLogin(user)
            assertEquals(0, updated.loginFailCount)
            assertNull(updated.lockedUntil)
        }

        @Test
        fun `should_returnSame_when_noFailures`() {
            val user = createTestUser()
            val updated = service.recordSuccessfulLogin(user)
            assertEquals(0, updated.loginFailCount)
        }
    }

    private fun createTestUser(
        loginFailCount: Int = 0,
        lockedUntil: Instant? = null,
    ): User =
        User(
            id = UserId.generate(),
            email = Email.of("test@example.com"),
            nickname = Nickname("testuser"),
            provider = Provider.EMAIL,
            passwordHash = HashedPassword("hashed"),
            loginFailCount = loginFailCount,
            lockedUntil = lockedUntil,
        )
}
