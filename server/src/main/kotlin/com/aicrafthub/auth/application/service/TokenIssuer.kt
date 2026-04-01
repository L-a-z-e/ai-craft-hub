package com.aicrafthub.auth.application.service

import com.aicrafthub.auth.application.dto.AuthResult
import com.aicrafthub.auth.application.port.outbound.RefreshTokenLogEntry
import com.aicrafthub.auth.application.port.outbound.RefreshTokenLogRepository
import com.aicrafthub.auth.application.port.outbound.RefreshTokenStore
import com.aicrafthub.auth.application.port.outbound.TokenAction
import com.aicrafthub.auth.application.port.outbound.TokenProvider
import com.aicrafthub.auth.domain.model.User
import org.springframework.stereotype.Component
import java.time.Duration

/**
 * 토큰 발급 공통 로직. 여러 UseCase에서 재사용한다.
 */
@Component
class TokenIssuer(
    private val tokenProvider: TokenProvider,
    private val refreshTokenStore: RefreshTokenStore,
    private val refreshTokenLogRepository: RefreshTokenLogRepository,
) {
    fun issue(user: User): AuthResult {
        val accessToken = tokenProvider.generateAccessToken(user)
        val refreshTokenInfo = tokenProvider.generateRefreshToken(user)

        refreshTokenStore.store(
            jti = refreshTokenInfo.jti,
            userId = user.id,
            familyId = refreshTokenInfo.familyId,
            ttl = REFRESH_TOKEN_TTL,
        )
        refreshTokenStore.addToUserTokenSet(user.id, refreshTokenInfo.jti, REFRESH_TOKEN_TTL)
        refreshTokenLogRepository.log(
            RefreshTokenLogEntry(
                userId = user.id,
                tokenJti = refreshTokenInfo.jti,
                familyId = refreshTokenInfo.familyId,
                action = TokenAction.ISSUED,
            ),
        )

        return AuthResult.of(accessToken, refreshTokenInfo.token, user)
    }

    companion object {
        val REFRESH_TOKEN_TTL: Duration = Duration.ofDays(7)
    }
}
