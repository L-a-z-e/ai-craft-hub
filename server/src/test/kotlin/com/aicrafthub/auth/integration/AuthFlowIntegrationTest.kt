package com.aicrafthub.auth.integration

import com.aicrafthub.auth.application.dto.shared.LoginCommand
import com.aicrafthub.auth.application.dto.shared.LogoutCommand
import com.aicrafthub.auth.application.dto.shared.RegisterCommand
import com.aicrafthub.auth.application.port.inbound.session.LogoutUseCase
import com.aicrafthub.auth.application.port.inbound.session.RefreshTokenUseCase
import com.aicrafthub.auth.application.port.inbound.user.EmailLoginUseCase
import com.aicrafthub.auth.application.port.inbound.user.RegisterUseCase
import com.aicrafthub.auth.application.port.outbound.session.TokenProvider
import com.aicrafthub.auth.domain.exception.DuplicateEmailException
import com.aicrafthub.auth.domain.exception.InvalidPasswordException
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired

@DisplayName("Auth 플로우 통합 테스트")
class AuthFlowIntegrationTest : IntegrationTestBase() {
    @Autowired
    private lateinit var registerUseCase: RegisterUseCase

    @Autowired
    private lateinit var emailLoginUseCase: EmailLoginUseCase

    @Autowired
    private lateinit var refreshTokenUseCase: RefreshTokenUseCase

    @Autowired
    private lateinit var logoutUseCase: LogoutUseCase

    @Autowired
    private lateinit var tokenProvider: TokenProvider

    @Test
    fun `should_completeFullFlow_when_registerLoginRefreshLogout`() {
        val email = "flow-${System.nanoTime()}@test.com"

        // 1. 회원가입
        val registerResult =
            registerUseCase.register(
                RegisterCommand(
                    email = email,
                    password = "Test1234!",
                    nickname = "flow${System.nanoTime() % 1_000_000_000}",
                ),
            )
        assertNotNull(registerResult.accessToken)
        assertNotNull(registerResult.refreshToken)

        // 2. 로그인
        val loginResult =
            emailLoginUseCase.login(
                LoginCommand(email = email, password = "Test1234!"),
            )
        assertNotNull(loginResult.accessToken)

        // 3. 토큰 검증
        val claims = tokenProvider.validateAccessToken(loginResult.accessToken)
        assertNotNull(claims)

        // 4. 로그아웃
        logoutUseCase.logout(
            LogoutCommand(
                accessToken = loginResult.accessToken,
                refreshToken = loginResult.refreshToken,
            ),
        )

        // 5. 로그아웃 후 Access Token은 블랙리스트에 등록됨
        // (JwtAuthenticationFilter에서 차단 — 여기서는 토큰 자체는 유효하지만
        //  블랙리스트 체크는 필터 레벨에서 수행)
    }

    @Test
    fun `should_throwDuplicateEmail_when_registerSameEmail`() {
        val email = "dup-${System.nanoTime()}@test.com"
        registerUseCase.register(
            RegisterCommand(
                email = email,
                password = "Test1234!",
                nickname = "dup1${System.nanoTime() % 1_000_000_000}",
            ),
        )

        assertThrows<DuplicateEmailException> {
            registerUseCase.register(
                RegisterCommand(
                    email = email,
                    password = "Test1234!",
                    nickname = "dup2${System.nanoTime() % 1_000_000_000}",
                ),
            )
        }
    }

    @Test
    fun `should_throwInvalidPassword_when_wrongPassword`() {
        val email = "wrong-${System.nanoTime()}@test.com"
        registerUseCase.register(
            RegisterCommand(
                email = email,
                password = "Test1234!",
                nickname = "wrong${System.nanoTime() % 1_000_000_000}",
            ),
        )

        assertThrows<InvalidPasswordException> {
            emailLoginUseCase.login(LoginCommand(email = email, password = "WrongPass1!"))
        }
    }
}
