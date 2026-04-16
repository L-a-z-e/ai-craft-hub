package com.aicrafthub.auth.application.service.user

import com.aicrafthub.auth.application.dto.shared.ChangePasswordCommand
import com.aicrafthub.auth.application.port.outbound.user.PasswordEncoder
import com.aicrafthub.auth.application.port.outbound.user.UserRepository
import com.aicrafthub.auth.domain.exception.InvalidPasswordException
import com.aicrafthub.auth.domain.exception.UserNotFoundException
import com.aicrafthub.auth.domain.model.shared.Provider
import com.aicrafthub.auth.domain.model.user.Email
import com.aicrafthub.auth.domain.model.user.HashedPassword
import com.aicrafthub.auth.domain.model.user.Nickname
import com.aicrafthub.auth.domain.model.user.Password
import com.aicrafthub.auth.domain.model.user.User
import com.aicrafthub.auth.domain.model.user.UserId
import com.aicrafthub.auth.domain.model.user.UserStatus
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@Suppress("NonAsciiCharacters")
@DisplayName("ChangePasswordService")
class ChangePasswordServiceTest {
    private val userRepository = mockk<UserRepository>()
    private val passwordEncoder = mockk<PasswordEncoder>()
    private lateinit var service: ChangePasswordService

    private val testUserId = UserId.generate()
    private val currentHash = HashedPassword("current-hashed")
    private val newHash = HashedPassword("new-hashed")

    @BeforeEach
    fun setUp() {
        service = ChangePasswordService(userRepository, passwordEncoder)
    }

    @Nested
    @DisplayName("비밀번호 변경")
    inner class ChangePassword {
        @Test
        fun `should_changePassword_when_validCurrentPassword`() {
            val command = ChangePasswordCommand(testUserId, "Current1!", "NewPass1!")
            val user = createTestUser()
            val userSlot = slot<User>()

            every { userRepository.findById(testUserId) } returns user
            every { passwordEncoder.matches(Password("Current1!"), currentHash) } returns true
            every { passwordEncoder.encode(Password("NewPass1!")) } returns newHash
            every { userRepository.save(capture(userSlot)) } answers { userSlot.captured }

            service.changePassword(command)

            verify { userRepository.save(any()) }
            assertEquals(newHash, userSlot.captured.passwordHash)
        }

        @Test
        fun `should_throw_when_wrongCurrentPassword`() {
            val command = ChangePasswordCommand(testUserId, "WrongPass1!", "NewPass1!")
            val user = createTestUser()

            every { userRepository.findById(testUserId) } returns user
            every { passwordEncoder.matches(Password("WrongPass1!"), currentHash) } returns false

            assertThrows<InvalidPasswordException> {
                service.changePassword(command)
            }
        }

        @Test
        fun `should_throw_when_userNotFound`() {
            val command = ChangePasswordCommand(testUserId, "Current1!", "NewPass1!")

            every { userRepository.findById(testUserId) } returns null

            assertThrows<UserNotFoundException> {
                service.changePassword(command)
            }
        }

        @Test
        fun `should_throw_when_socialUserNoPassword`() {
            val command = ChangePasswordCommand(testUserId, "Current1!", "NewPass1!")
            val socialUser = createTestUser(passwordHash = null)

            every { userRepository.findById(testUserId) } returns socialUser

            assertThrows<InvalidPasswordException> {
                service.changePassword(command)
            }
        }

        @Test
        fun `should_throw_when_deletedUser`() {
            val command = ChangePasswordCommand(testUserId, "Current1!", "NewPass1!")
            val deletedUser = createTestUser(status = UserStatus.DELETED)

            every { userRepository.findById(testUserId) } returns deletedUser

            assertThrows<UserNotFoundException> {
                service.changePassword(command)
            }
        }
    }

    private fun createTestUser(
        passwordHash: HashedPassword? = currentHash,
        status: UserStatus = UserStatus.ACTIVE,
    ): User =
        User(
            id = testUserId,
            email = Email.of("test@example.com"),
            nickname = Nickname("testuser"),
            provider = Provider.EMAIL,
            passwordHash = passwordHash,
            status = status,
        )
}
