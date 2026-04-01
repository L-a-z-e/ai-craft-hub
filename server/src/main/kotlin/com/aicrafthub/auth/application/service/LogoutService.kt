package com.aicrafthub.auth.application.service

import com.aicrafthub.auth.application.dto.LogoutCommand
import com.aicrafthub.auth.application.port.inbound.LogoutUseCase
import com.aicrafthub.auth.application.port.outbound.RefreshTokenLogEntry
import com.aicrafthub.auth.application.port.outbound.RefreshTokenLogRepository
import com.aicrafthub.auth.application.port.outbound.RefreshTokenStore
import com.aicrafthub.auth.application.port.outbound.TokenAction
import com.aicrafthub.auth.application.port.outbound.TokenBlacklist
import com.aicrafthub.auth.application.port.outbound.TokenProvider
import org.springframework.stereotype.Service

@Service
class LogoutService(
    private val tokenProvider: TokenProvider,
    private val tokenBlacklist: TokenBlacklist,
    private val refreshTokenStore: RefreshTokenStore,
    private val refreshTokenLogRepository: RefreshTokenLogRepository,
) : LogoutUseCase {
    override fun logout(command: LogoutCommand) {
        // Access Token 블랙리스트 등록
        val accessClaims = tokenProvider.validateAccessToken(command.accessToken)
        if (accessClaims != null) {
            val remainingExpiry = tokenProvider.getAccessTokenRemainingExpiry(command.accessToken)
            if (remainingExpiry != null) {
                tokenBlacklist.blacklist(accessClaims.jti, remainingExpiry)
            }
        }

        // Refresh Token 무효화
        val refreshClaims = tokenProvider.validateRefreshToken(command.refreshToken)
        if (refreshClaims != null) {
            val stored = refreshTokenStore.find(refreshClaims.jti)
            refreshTokenStore.revoke(refreshClaims.jti)
            if (stored != null) {
                refreshTokenLogRepository.log(
                    RefreshTokenLogEntry(
                        userId = stored.userId,
                        tokenJti = refreshClaims.jti,
                        familyId = stored.familyId,
                        action = TokenAction.REVOKED,
                    ),
                )
            }
        }
    }
}
