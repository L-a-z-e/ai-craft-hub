package com.aicrafthub.auth.application.service.user

import com.aicrafthub.auth.application.port.outbound.user.UserRepository
import com.aicrafthub.auth.domain.exception.UserNotFoundException
import com.aicrafthub.auth.domain.model.shared.Provider
import com.aicrafthub.auth.domain.model.user.Email
import com.aicrafthub.auth.domain.model.user.HashedPassword
import com.aicrafthub.auth.domain.model.user.Nickname
import com.aicrafthub.auth.domain.model.user.User
import com.aicrafthub.auth.domain.model.user.UserId
import com.aicrafthub.auth.domain.model.user.UserStatus
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@Suppress("NonAsciiCharacters")
@DisplayName("WithdrawUserService")
class WithdrawUserServiceTest {
    private val userRepository = mockk<UserRepository>()
    private lateinit var service: WithdrawUserService

    private val testUserId = UserId.generate()

    @BeforeEach
    fun setUp() {
        service = WithdrawUserService(userRepository)
    }

    @Nested
    @DisplayName("회원 탈퇴")
    inner class Withdraw {
        @Test
        fun `should_withdraw_when_activeUser`() {
            val user = createTestUser(status = UserStatus.ACTIVE)
            val userSlot = slot<User>()

            every { userRepository.findById(testUserId) } returns user
            every { userRepository.save(capture(userSlot)) } answers { userSlot.captured }

            service.withdraw(testUserId)

            verify { userRepository.save(any()) }
        }

        @Test
        fun `should_throw_when_alreadyDeleted`() {
            val user = createTestUser(status = UserStatus.DELETED)

            every { userRepository.findById(testUserId) } returns user

            assertThrows<UserNotFoundException> {
                service.withdraw(testUserId)
            }
        }

        @Test
        fun `should_throw_when_alreadyWithdrawn`() {
            val user = createTestUser(status = UserStatus.WITHDRAWN)

            every { userRepository.findById(testUserId) } returns user

            assertThrows<UserNotFoundException> {
                service.withdraw(testUserId)
            }
        }

        @Test
        fun `should_throw_when_userNotFound`() {
            every { userRepository.findById(testUserId) } returns null

            assertThrows<UserNotFoundException> {
                service.withdraw(testUserId)
            }
        }
    }

    private fun createTestUser(status: UserStatus = UserStatus.ACTIVE): User =
        User(
            id = testUserId,
            email = Email.of("test@example.com"),
            nickname = Nickname("testuser"),
            provider = Provider.EMAIL,
            passwordHash = HashedPassword("hashed"),
            status = status,
        )
}
