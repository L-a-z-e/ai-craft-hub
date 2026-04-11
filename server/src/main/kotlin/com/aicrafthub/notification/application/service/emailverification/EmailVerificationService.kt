package com.aicrafthub.notification.application.service.emailverification

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.CommonErrorCode
import com.aicrafthub.notification.application.port.inbound.emailverification.VerifyEmailUseCase
import com.aicrafthub.notification.application.port.outbound.EmailSenderPort
import com.aicrafthub.notification.application.port.outbound.UserInfoPort
import com.aicrafthub.notification.domain.model.shared.NotificationErrorCode
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Duration
import java.time.Instant
import java.util.UUID

/**
 * 이메일 인증 서비스.
 */
@Service
@Transactional
class EmailVerificationService(
    private val userInfoPort: UserInfoPort,
    private val emailSenderPort: EmailSenderPort,
    @Value("\${app.notification.verification-link-base}")
    private val verificationLinkBase: String,
    @Value("\${app.notification.verification-token-expiry:24h}")
    private val tokenExpiry: Duration,
) : VerifyEmailUseCase {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun requestVerification(userId: UUID) {
        if (userInfoPort.isEmailVerified(userId)) {
            throw BusinessException(NotificationErrorCode.EMAIL_ALREADY_VERIFIED)
        }

        val userInfo =
            userInfoPort.getEmailAndNickname(userId)
                ?: throw BusinessException(CommonErrorCode.RESOURCE_NOT_FOUND, "사용자를 찾을 수 없습니다: $userId")

        if (userInfo.email == null) {
            throw BusinessException(CommonErrorCode.INVALID_INPUT, "이메일이 설정되지 않았습니다")
        }

        val token = UUID.randomUUID().toString().replace("-", "")
        val expiresAt = Instant.now().plus(tokenExpiry)

        userInfoPort.setVerifyToken(userId, token, expiresAt)

        val verificationLink = "$verificationLinkBase?token=$token"
        emailSenderPort.sendVerificationEmail(userInfo.email, userInfo.nickname, verificationLink)

        log.info("action=verification_requested, userId={}", userId)
    }

    override fun verify(token: String) {
        val info =
            userInfoPort.findByVerifyToken(token)
                ?: throw BusinessException(NotificationErrorCode.EMAIL_VERIFY_TOKEN_INVALID)

        if (info.expiresAt != null && info.expiresAt.isBefore(Instant.now())) {
            throw BusinessException(NotificationErrorCode.EMAIL_VERIFY_TOKEN_EXPIRED)
        }

        userInfoPort.setEmailVerified(info.userId)

        log.info("action=email_verified, userId={}", info.userId)
    }
}
