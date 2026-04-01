package com.aicrafthub.auth.application.port.outbound

import com.aicrafthub.auth.domain.model.UserId

/**
 * Refresh Token 감사 로그 저장소.
 */
interface RefreshTokenLogRepository {
    fun log(entry: RefreshTokenLogEntry)

    fun existsByJtiAndAction(
        jti: String,
        action: TokenAction,
    ): Boolean
}

data class RefreshTokenLogEntry(
    val userId: UserId,
    val tokenJti: String,
    val familyId: String,
    val action: TokenAction,
    val ipAddress: String? = null,
    val userAgent: String? = null,
)

enum class TokenAction {
    ISSUED,
    USED,
    REVOKED,
    THEFT_DETECTED,
}
