package com.aicrafthub.notification.application.port.outbound

import java.time.Instant
import java.util.UUID

/**
 * 사용자 정보 조회 포트 (Anti-Corruption Layer).
 * auth 모듈에 의존하지 않고 users 테이블을 직접 조회한다.
 */
interface UserInfoPort {
    fun getEmailAndNickname(userId: UUID): UserEmailInfo?

    fun isEmailVerified(userId: UUID): Boolean

    fun findByVerifyToken(token: String): EmailVerificationInfo?

    fun setEmailVerified(userId: UUID)

    fun setVerifyToken(
        userId: UUID,
        token: String,
        expiresAt: Instant,
    )
}

data class UserEmailInfo(
    val email: String?,
    val nickname: String,
)

data class EmailVerificationInfo(
    val userId: UUID,
    val email: String?,
    val expiresAt: Instant?,
)
