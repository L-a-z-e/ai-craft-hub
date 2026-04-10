package com.aicrafthub.auth.application.port.outbound.session

import com.aicrafthub.auth.domain.model.user.User
import com.aicrafthub.auth.domain.model.user.UserId
import java.time.Duration

interface TokenProvider {
    fun generateAccessToken(user: User): String

    fun generateRefreshToken(user: User): TokenInfo

    fun validateAccessToken(token: String): TokenClaims?

    fun validateRefreshToken(token: String): TokenClaims?

    fun getAccessTokenRemainingExpiry(token: String): Duration?

    fun getRefreshTokenExpiry(): Duration
}

data class TokenInfo(
    val token: String,
    val jti: String,
    val familyId: String,
)

data class TokenClaims(
    val userId: UserId,
    val jti: String,
    val familyId: String? = null,
    val roles: List<String> = emptyList(),
)
