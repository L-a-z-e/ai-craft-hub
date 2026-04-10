package com.aicrafthub.auth.application.service.session

import com.aicrafthub.auth.application.dto.shared.AuthResult
import com.aicrafthub.auth.application.dto.shared.RefreshCommand
import com.aicrafthub.auth.application.port.inbound.session.RefreshTokenUseCase
import com.aicrafthub.auth.application.port.outbound.session.RefreshTokenLogEntry
import com.aicrafthub.auth.application.port.outbound.session.RefreshTokenLogRepository
import com.aicrafthub.auth.application.port.outbound.session.RefreshTokenStore
import com.aicrafthub.auth.application.port.outbound.session.TokenProvider
import com.aicrafthub.auth.application.port.outbound.user.UserRepository
import com.aicrafthub.auth.domain.exception.UserNotFoundException
import com.aicrafthub.auth.domain.model.session.TokenAction
import com.aicrafthub.auth.domain.model.shared.AuthErrorCode
import com.aicrafthub.auth.domain.model.user.UserId
import com.aicrafthub.common.domain.model.BusinessException
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class RefreshTokenService(
    private val tokenProvider: TokenProvider,
    private val refreshTokenStore: RefreshTokenStore,
    private val refreshTokenLogRepository: RefreshTokenLogRepository,
    private val userRepository: UserRepository,
    private val tokenIssuer: TokenIssuer,
) : RefreshTokenUseCase {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun refresh(command: RefreshCommand): AuthResult {
        val claims =
            tokenProvider.validateRefreshToken(command.refreshToken)
                ?: throw BusinessException(AuthErrorCode.INVALID_TOKEN)

        val stored = refreshTokenStore.find(claims.jti)
        if (stored == null) {
            handlePotentialTheft(claims.jti, claims.userId)
            throw BusinessException(AuthErrorCode.INVALID_TOKEN)
        }

        // 기존 토큰 무효화
        refreshTokenStore.revoke(claims.jti)
        refreshTokenLogRepository.log(
            RefreshTokenLogEntry(
                userId = stored.userId,
                tokenJti = claims.jti,
                familyId = stored.familyId,
                action = TokenAction.USED,
            ),
        )

        val user =
            userRepository.findById(stored.userId)
                ?: throw UserNotFoundException()

        return tokenIssuer.issue(user)
    }

    /**
     * 이미 소비된 토큰 재사용 감지 시 해당 사용자의 전체 세션을 무효화한다.
     * TTL 만료(정상)와 도난(USED 후 재사용)을 구분한다.
     */
    private fun handlePotentialTheft(
        jti: String,
        userId: UserId,
    ) {
        // USED 기록이 있으면 → 이미 rotation된 토큰이 재사용됨 = 도난
        // ISSUED만 있거나 기록 없으면 → TTL 만료에 의한 정상 소멸
        val wasUsed = refreshTokenLogRepository.existsByJtiAndAction(jti, TokenAction.USED)
        if (wasUsed) {
            log.warn("Refresh token theft detected: jti={}, userId={}", jti, userId)
            refreshTokenStore.revokeAllForUser(userId)
            refreshTokenLogRepository.log(
                RefreshTokenLogEntry(
                    userId = userId,
                    tokenJti = jti,
                    familyId = UNKNOWN_FAMILY,
                    action = TokenAction.THEFT_DETECTED,
                ),
            )
        } else {
            log.debug("Refresh token expired normally: jti={}, userId={}", jti, userId)
        }
    }

    companion object {
        private const val UNKNOWN_FAMILY = "UNKNOWN"
    }
}
