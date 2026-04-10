package com.aicrafthub.auth.application.service.session

import com.aicrafthub.auth.application.dto.shared.AuthResult
import com.aicrafthub.auth.application.dto.shared.AuthenticatedUser
import com.aicrafthub.auth.application.dto.shared.RefreshCommand
import com.aicrafthub.auth.application.port.outbound.session.RefreshTokenLogRepository
import com.aicrafthub.auth.application.port.outbound.session.RefreshTokenStore
import com.aicrafthub.auth.application.port.outbound.session.StoredRefreshToken
import com.aicrafthub.auth.application.port.outbound.session.TokenClaims
import com.aicrafthub.auth.application.port.outbound.session.TokenProvider
import com.aicrafthub.auth.application.port.outbound.user.UserRepository
import com.aicrafthub.auth.domain.model.session.TokenAction
import com.aicrafthub.auth.domain.model.shared.Provider
import com.aicrafthub.auth.domain.model.user.Email
import com.aicrafthub.auth.domain.model.user.HashedPassword
import com.aicrafthub.auth.domain.model.user.Nickname
import com.aicrafthub.auth.domain.model.user.User
import com.aicrafthub.auth.domain.model.user.UserId
import com.aicrafthub.common.domain.model.BusinessException
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows

@DisplayName("RefreshTokenService")
class RefreshTokenServiceTest {
    private val tokenProvider = mockk<TokenProvider>()
    private val refreshTokenStore = mockk<RefreshTokenStore>(relaxed = true)
    private val refreshTokenLogRepository = mockk<RefreshTokenLogRepository>(relaxed = true)
    private val userRepository = mockk<UserRepository>()
    private val tokenIssuer = mockk<TokenIssuer>()
    private lateinit var service: RefreshTokenService

    private val testUserId = UserId.generate()
    private val testJti = "test-jti"
    private val testFamilyId = "test-family"

    @BeforeEach
    fun setUp() {
        service =
            RefreshTokenService(
                tokenProvider,
                refreshTokenStore,
                refreshTokenLogRepository,
                userRepository,
                tokenIssuer,
            )
    }

    @Nested
    @DisplayName("정상 갱신")
    inner class NormalRefresh {
        @Test
        fun `should_issueNewTokens_when_validRefreshToken`() {
            val command = RefreshCommand("valid-refresh-token")

            every { tokenProvider.validateRefreshToken(any()) } returns
                TokenClaims(testUserId, testJti, testFamilyId)
            every { refreshTokenStore.find(testJti) } returns
                StoredRefreshToken(testUserId, testFamilyId)
            every { userRepository.findById(testUserId) } returns createTestUser()
            every { tokenIssuer.issue(any()) } returns mockAuthResult()

            service.refresh(command)

            verify { refreshTokenStore.revoke(testJti) }
            verify { refreshTokenLogRepository.log(match { it.action == TokenAction.USED }) }
            verify { tokenIssuer.issue(any()) }
        }
    }

    @Nested
    @DisplayName("토큰 도난 감지")
    inner class TheftDetection {
        @Test
        fun `should_revokeAll_when_reusedToken`() {
            val command = RefreshCommand("reused-token")

            every { tokenProvider.validateRefreshToken(any()) } returns
                TokenClaims(testUserId, testJti, testFamilyId)
            every { refreshTokenStore.find(testJti) } returns null
            every { refreshTokenLogRepository.existsByJtiAndAction(testJti, TokenAction.USED) } returns true

            assertThrows<BusinessException> { service.refresh(command) }

            verify { refreshTokenStore.revokeAllForUser(testUserId) }
            verify { refreshTokenLogRepository.log(match { it.action == TokenAction.THEFT_DETECTED }) }
        }
    }

    @Nested
    @DisplayName("유효하지 않은 토큰")
    inner class InvalidToken {
        @Test
        fun `should_throw_when_invalidSignature`() {
            val command = RefreshCommand("invalid-token")
            every { tokenProvider.validateRefreshToken(any()) } returns null

            assertThrows<BusinessException> { service.refresh(command) }
        }
    }

    private fun createTestUser(): User =
        User(
            id = testUserId,
            email = Email.of("test@example.com"),
            nickname = Nickname("testuser"),
            provider = Provider.EMAIL,
            passwordHash = HashedPassword("hashed"),
        )

    private fun mockAuthResult(): AuthResult =
        AuthResult(
            accessToken = "new-access",
            refreshToken = "new-refresh",
            user =
                AuthenticatedUser(
                    id = testUserId,
                    email = "test@example.com",
                    nickname = "testuser",
                    provider = Provider.EMAIL,
                ),
        )
}
