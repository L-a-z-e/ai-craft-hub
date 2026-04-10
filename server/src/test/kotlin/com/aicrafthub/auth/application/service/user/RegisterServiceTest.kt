package com.aicrafthub.auth.application.service.user

import com.aicrafthub.auth.application.dto.shared.AuthResult
import com.aicrafthub.auth.application.dto.shared.AuthenticatedUser
import com.aicrafthub.auth.application.dto.shared.RegisterCommand
import com.aicrafthub.auth.application.port.outbound.user.PasswordEncoder
import com.aicrafthub.auth.application.port.outbound.user.UserRepository
import com.aicrafthub.auth.application.service.session.TokenIssuer
import com.aicrafthub.auth.domain.exception.DuplicateEmailException
import com.aicrafthub.auth.domain.exception.DuplicateNicknameException
import com.aicrafthub.auth.domain.model.shared.Provider
import com.aicrafthub.auth.domain.model.user.Email
import com.aicrafthub.auth.domain.model.user.HashedPassword
import com.aicrafthub.auth.domain.model.user.Nickname
import com.aicrafthub.auth.domain.model.user.Password
import com.aicrafthub.auth.domain.model.user.User
import com.aicrafthub.auth.domain.model.user.UserId
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName("RegisterService")
class RegisterServiceTest {
    private val userRepository = mockk<UserRepository>()
    private val passwordEncoder = mockk<PasswordEncoder>()
    private val tokenIssuer = mockk<TokenIssuer>()
    private lateinit var service: RegisterService

    private val testEmail = Email.of("test@example.com")
    private val testNickname = Nickname("testuser")
    private val testPassword = Password("Pass1234!")

    @BeforeEach
    fun setUp() {
        service = RegisterService(userRepository, passwordEncoder, tokenIssuer)
    }

    @Test
    fun `should_register_when_validInput`() {
        val command = RegisterCommand("test@example.com", "Pass1234!", "testuser")
        val userSlot = slot<User>()

        every { userRepository.existsByEmail(testEmail) } returns false
        every { userRepository.existsByNickname(testNickname) } returns false
        every { passwordEncoder.encode(testPassword) } returns HashedPassword("hashed")
        every { userRepository.save(capture(userSlot)) } answers { userSlot.captured }
        every { tokenIssuer.issue(match<User> { it.provider == Provider.EMAIL }) } returns mockAuthResult()

        val result = service.register(command)

        assertEquals("access-token", result.accessToken)
        verify { userRepository.save(userSlot.captured) }
        assertEquals(Provider.EMAIL, userSlot.captured.provider)
    }

    @Test
    fun `should_throw_when_duplicateEmail`() {
        val command = RegisterCommand("dup@example.com", "Pass1234!", "testuser")
        every { userRepository.existsByEmail(Email.of("dup@example.com")) } returns true

        assertThrows<DuplicateEmailException> { service.register(command) }
    }

    @Test
    fun `should_throw_when_duplicateNickname`() {
        val command = RegisterCommand("test@example.com", "Pass1234!", "dupnick")
        every { userRepository.existsByEmail(testEmail) } returns false
        every { userRepository.existsByNickname(Nickname("dupnick")) } returns true

        assertThrows<DuplicateNicknameException> { service.register(command) }
    }

    @Test
    fun `should_throw_when_weakPassword`() {
        val command = RegisterCommand("test@example.com", "weak", "testuser")

        assertThrows<IllegalArgumentException> { service.register(command) }
    }

    private fun mockAuthResult(): AuthResult =
        AuthResult(
            accessToken = "access-token",
            refreshToken = "refresh-token",
            user =
                AuthenticatedUser(
                    id = UserId.generate(),
                    email = "test@example.com",
                    nickname = "testuser",
                    provider = Provider.EMAIL,
                ),
        )
}
