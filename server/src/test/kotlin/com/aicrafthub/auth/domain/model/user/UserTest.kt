package com.aicrafthub.auth.domain.model.user

import com.aicrafthub.auth.domain.model.shared.Provider
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant

@DisplayName("User Aggregate Root")
class UserTest {
    @Nested
    @DisplayName("이메일 사용자 생성")
    inner class CreateEmailUser {
        @Test
        fun `should_create_when_validInput`() {
            val user =
                User.createEmailUser(
                    email = Email.of("test@example.com"),
                    nickname = Nickname("testuser"),
                    passwordHash = HashedPassword("hashed"),
                )
            assertEquals(Provider.EMAIL, user.provider)
            assertNotNull(user.passwordHash)
            assertEquals(0, user.loginFailCount)
            assertNull(user.lockedUntil)
        }
    }

    @Nested
    @DisplayName("소셜 사용자 생성")
    inner class CreateSocialUser {
        @Test
        fun `should_create_when_kakaoProvider`() {
            val user =
                User.createSocialUser(
                    email = Email.of("kakao@example.com"),
                    nickname = Nickname("카카오유저"),
                    provider = Provider.KAKAO,
                    providerId = "kakao-12345",
                    profileImageUrl = "https://example.com/profile.jpg",
                )
            assertEquals(Provider.KAKAO, user.provider)
            assertEquals("kakao-12345", user.providerId)
            assertNull(user.passwordHash)
        }

        @Test
        fun `should_throw_when_emailProvider`() {
            assertThrows<IllegalArgumentException> {
                User.createSocialUser(
                    email = Email.of("email@example.com"),
                    nickname = Nickname("emailuser"),
                    provider = Provider.EMAIL,
                    providerId = "some-id",
                )
            }
        }
    }

    @Nested
    @DisplayName("로그인 실패 관리")
    inner class LoginFailManagement {
        @Test
        fun `should_increment_when_failedLogin`() {
            val user = createTestUser()
            val updated = user.incrementLoginFailCount()
            assertEquals(1, updated.loginFailCount)
            assertEquals(0, user.loginFailCount) // 원본 불변 확인
        }

        @Test
        fun `should_lock_when_lockCalled`() {
            val lockUntil = Instant.now().plusSeconds(900)
            val user = createTestUser()
            val locked = user.lock(lockUntil)
            assertTrue(locked.isLocked())
            assertEquals(lockUntil, locked.lockedUntil)
        }

        @Test
        fun `should_reset_when_successfulLogin`() {
            val user = createTestUser(loginFailCount = 3)
            val reset = user.resetLoginFailCount()
            assertEquals(0, reset.loginFailCount)
            assertNull(reset.lockedUntil)
        }

        @Test
        fun `should_notBeLocked_when_lockTimeExpired`() {
            val user = createTestUser(lockedUntil = Instant.now().minusSeconds(1))
            assertFalse(user.isLocked())
        }
    }

    @Nested
    @DisplayName("프로필 수정")
    inner class UpdateProfile {
        @Test
        fun `should_updateNickname_when_profileUpdated`() {
            val user = createTestUser()
            val updated = user.updateProfile(nickname = Nickname("새닉네임"))
            assertEquals("새닉네임", updated.nickname.value)
            assertEquals(user.email, updated.email) // 이메일 불변
        }

        @Test
        fun `should_updateDomains_when_profileUpdated`() {
            val user = createTestUser()
            val updated = user.updateProfile(domains = listOf("AI", "Backend"))
            assertEquals(listOf("AI", "Backend"), updated.domains)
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
