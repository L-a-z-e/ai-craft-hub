package com.aicrafthub.auth.application.service.user

import com.aicrafthub.auth.application.dto.shared.AuthResult
import com.aicrafthub.auth.application.dto.shared.AuthenticatedUser
import com.aicrafthub.auth.application.dto.shared.LoginCommand
import com.aicrafthub.auth.application.port.outbound.user.PasswordEncoder
import com.aicrafthub.auth.application.port.outbound.user.UserRepository
import com.aicrafthub.auth.application.service.session.TokenIssuer
import com.aicrafthub.auth.domain.exception.AccountLockedException
import com.aicrafthub.auth.domain.exception.InvalidPasswordException
import com.aicrafthub.auth.domain.model.shared.Provider
import com.aicrafthub.auth.domain.model.user.Email
import com.aicrafthub.auth.domain.model.user.HashedPassword
import com.aicrafthub.auth.domain.model.user.Nickname
import com.aicrafthub.auth.domain.model.user.Password
import com.aicrafthub.auth.domain.model.user.User
import com.aicrafthub.auth.domain.model.user.UserId
import com.aicrafthub.auth.domain.service.user.UserDomainService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant

@DisplayName("EmailLoginService")
class EmailLoginServiceTest {
    private val userRepository = mockk<UserRepository>()
    private val passwordEncoder = mockk<PasswordEncoder>()
    private val userDomainService = UserDomainService()
    private val tokenIssuer = mockk<TokenIssuer>()
    private lateinit var service: EmailLoginService

    private val testEmail = Email.of("test@example.com")
    private val testPassword = Password("Pass1234!")

    @BeforeEach
    fun setUp() {
        service = EmailLoginService(userRepository, passwordEncoder, userDomainService, tokenIssuer)
    }

    @Test
    fun `should_login_when_validCredentials`() {
        val command = LoginCommand("test@example.com", "Pass1234!")
        val user = createTestUser()

        every { userRepository.findByEmail(testEmail) } returns user
        every { passwordEncoder.matches(testPassword, user.passwordHash!!) } returns true
        every { userRepository.save(user) } returns user
        every { tokenIssuer.issue(user) } returns mockAuthResult()

        service.login(command)

        verify { tokenIssuer.issue(user) }
    }

    @Test
    fun `should_throw_when_userNotFound`() {
        val command = LoginCommand("notfound@example.com", "Pass1234!")
        every { userRepository.findByEmail(Email.of("notfound@example.com")) } returns null

        assertThrows<InvalidPasswordException> { service.login(command) }
    }

    @Test
    fun `should_throw_and_incrementFail_when_wrongPassword`() {
        val command = LoginCommand("test@example.com", "Wrong123!")
        val user = createTestUser()
        val wrongPassword = Password("Wrong123!")

        every { userRepository.findByEmail(testEmail) } returns user
        every { passwordEncoder.matches(wrongPassword, user.passwordHash!!) } returns false
        every { userRepository.save(match<User> { it.loginFailCount == 1 }) } answers { firstArg() }

        assertThrows<InvalidPasswordException> { service.login(command) }
        verify { userRepository.save(match<User> { it.loginFailCount == 1 }) }
    }

    @Test
    fun `should_throw_when_accountLocked`() {
        val command = LoginCommand("test@example.com", "Pass1234!")
        val lockedUser = createTestUser(lockedUntil = Instant.now().plusSeconds(600))

        every { userRepository.findByEmail(testEmail) } returns lockedUser

        assertThrows<AccountLockedException> { service.login(command) }
    }

    private fun createTestUser(lockedUntil: Instant? = null): User =
        User(
            id = UserId.generate(),
            email = testEmail,
            nickname = Nickname("testuser"),
            provider = Provider.EMAIL,
            passwordHash = HashedPassword("hashed"),
            lockedUntil = lockedUntil,
        )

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
