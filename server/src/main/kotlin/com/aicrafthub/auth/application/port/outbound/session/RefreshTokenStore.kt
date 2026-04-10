package com.aicrafthub.auth.application.port.outbound.session

import com.aicrafthub.auth.domain.model.user.UserId
import java.time.Duration

interface RefreshTokenStore {
    fun store(
        jti: String,
        userId: UserId,
        familyId: String,
        ttl: Duration,
    )

    fun find(jti: String): StoredRefreshToken?

    fun revoke(jti: String)

    fun revokeAllForUser(userId: UserId)

    fun addToUserTokenSet(
        userId: UserId,
        jti: String,
        ttl: Duration,
    )
}

data class StoredRefreshToken(
    val userId: UserId,
    val familyId: String,
)
