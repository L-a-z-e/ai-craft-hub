package com.aicrafthub.notification.application.service

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.CommonErrorCode
import com.aicrafthub.notification.application.port.outbound.EmailSenderPort
import com.aicrafthub.notification.application.port.outbound.EmailVerificationInfo
import com.aicrafthub.notification.application.port.outbound.UserEmailInfo
import com.aicrafthub.notification.application.port.outbound.UserInfoPort
import com.aicrafthub.notification.application.service.emailverification.EmailVerificationService
import com.aicrafthub.notification.domain.model.shared.NotificationErrorCode
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Duration
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("EmailVerificationService")
class EmailVerificationServiceTest {
    private val userInfoPort = mockk<UserInfoPort>()
    private val emailSenderPort = mockk<EmailSenderPort>()
    private val verificationLinkBase = "https://example.com/verify"
    private val tokenExpiry: Duration = Duration.ofHours(24)
    private lateinit var service: EmailVerificationService

    @BeforeEach
    fun setUp() {
        service =
            EmailVerificationService(
                userInfoPort = userInfoPort,
                emailSenderPort = emailSenderPort,
                verificationLinkBase = verificationLinkBase,
                tokenExpiry = tokenExpiry,
            )
    }

    @Nested
    @DisplayName("인증 메일 발송 요청")
    inner class RequestVerification {
        @Test
        fun `should_sendVerification_when_requested`() {
            val userId = UUID.randomUUID()
            val tokenSlot = slot<String>()

            every { userInfoPort.isEmailVerified(userId) } returns false
            every { userInfoPort.getEmailAndNickname(userId) } returns
                UserEmailInfo(email = "test@example.com", nickname = "testuser")
            every { userInfoPort.setVerifyToken(userId, capture(tokenSlot), any()) } just runs
            every {
                emailSenderPort.sendVerificationEmail(
                    "test@example.com",
                    "testuser",
                    any(),
                )
            } just runs

            service.requestVerification(userId)

            verify { userInfoPort.setVerifyToken(userId, any(), any()) }
            verify { emailSenderPort.sendVerificationEmail("test@example.com", "testuser", any()) }
            assertTrue(tokenSlot.captured.length == 32)
        }

        @Test
        fun `should_throw_when_alreadyVerified`() {
            val userId = UUID.randomUUID()
            every { userInfoPort.isEmailVerified(userId) } returns true

            val ex =
                assertThrows<BusinessException> {
                    service.requestVerification(userId)
                }
            assertEquals(NotificationErrorCode.EMAIL_ALREADY_VERIFIED, ex.errorCode)
        }

        @Test
        fun `should_throw_when_userNotFound`() {
            val userId = UUID.randomUUID()
            every { userInfoPort.isEmailVerified(userId) } returns false
            every { userInfoPort.getEmailAndNickname(userId) } returns null

            val ex =
                assertThrows<BusinessException> {
                    service.requestVerification(userId)
                }
            assertEquals(CommonErrorCode.RESOURCE_NOT_FOUND, ex.errorCode)
        }

        @Test
        fun `should_throw_when_emailNotSet`() {
            val userId = UUID.randomUUID()
            every { userInfoPort.isEmailVerified(userId) } returns false
            every { userInfoPort.getEmailAndNickname(userId) } returns
                UserEmailInfo(email = null, nickname = "testuser")

            val ex =
                assertThrows<BusinessException> {
                    service.requestVerification(userId)
                }
            assertEquals(CommonErrorCode.INVALID_INPUT, ex.errorCode)
        }
    }

    @Nested
    @DisplayName("이메일 인증 처리")
    inner class Verify {
        @Test
        fun `should_verify_when_validToken`() {
            val token = "validtoken123"
            val userId = UUID.randomUUID()
            val info =
                EmailVerificationInfo(
                    userId = userId,
                    email = "test@example.com",
                    expiresAt = Instant.now().plusSeconds(3600),
                )

            every { userInfoPort.findByVerifyToken(token) } returns info
            every { userInfoPort.setEmailVerified(userId) } just runs

            service.verify(token)

            verify { userInfoPort.setEmailVerified(userId) }
        }

        @Test
        fun `should_throw_when_invalidToken`() {
            val token = "invalidtoken"
            every { userInfoPort.findByVerifyToken(token) } returns null

            val ex =
                assertThrows<BusinessException> {
                    service.verify(token)
                }
            assertEquals(NotificationErrorCode.EMAIL_VERIFY_TOKEN_INVALID, ex.errorCode)
        }

        @Test
        fun `should_throw_when_expiredToken`() {
            val token = "expiredtoken"
            val userId = UUID.randomUUID()
            val info =
                EmailVerificationInfo(
                    userId = userId,
                    email = "test@example.com",
                    expiresAt = Instant.now().minusSeconds(3600),
                )

            every { userInfoPort.findByVerifyToken(token) } returns info

            val ex =
                assertThrows<BusinessException> {
                    service.verify(token)
                }
            assertEquals(NotificationErrorCode.EMAIL_VERIFY_TOKEN_EXPIRED, ex.errorCode)
        }

        @Test
        fun `should_verify_when_expiresAtIsNull`() {
            val token = "notokenexpiry"
            val userId = UUID.randomUUID()
            val info =
                EmailVerificationInfo(
                    userId = userId,
                    email = "test@example.com",
                    expiresAt = null,
                )

            every { userInfoPort.findByVerifyToken(token) } returns info
            every { userInfoPort.setEmailVerified(userId) } just runs

            service.verify(token)

            verify { userInfoPort.setEmailVerified(userId) }
        }
    }
}
