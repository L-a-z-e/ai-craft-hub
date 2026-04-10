package com.aicrafthub.auth.application.service.session

import com.aicrafthub.auth.application.dto.shared.AuthResult
import com.aicrafthub.auth.application.port.outbound.session.RefreshTokenLogEntry
import com.aicrafthub.auth.application.port.outbound.session.RefreshTokenLogRepository
import com.aicrafthub.auth.application.port.outbound.session.RefreshTokenStore
import com.aicrafthub.auth.application.port.outbound.session.TokenProvider
import com.aicrafthub.auth.domain.model.session.TokenAction
import com.aicrafthub.auth.domain.model.user.User
import org.springframework.stereotype.Component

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
        val ttl = tokenProvider.getRefreshTokenExpiry()

        refreshTokenStore.store(
            jti = refreshTokenInfo.jti,
            userId = user.id,
            familyId = refreshTokenInfo.familyId,
            ttl = ttl,
        )
        refreshTokenStore.addToUserTokenSet(user.id, refreshTokenInfo.jti, ttl)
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
}
