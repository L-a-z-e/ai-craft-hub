package com.aicrafthub.auth.adapter.outbound.persistence

import com.aicrafthub.auth.application.port.outbound.RefreshTokenLogEntry
import com.aicrafthub.auth.application.port.outbound.RefreshTokenLogRepository
import com.aicrafthub.auth.application.port.outbound.TokenAction
import org.springframework.stereotype.Repository

@Repository
class RefreshTokenLogRepositoryAdapter(
    private val jpaRepository: RefreshTokenLogJpaRepository,
) : RefreshTokenLogRepository {
    override fun log(entry: RefreshTokenLogEntry) {
        jpaRepository.save(
            RefreshTokenLogJpaEntity(
                userId = entry.userId.value,
                tokenJti = entry.tokenJti,
                familyId = entry.familyId,
                action = entry.action.name,
                ipAddress = entry.ipAddress,
                userAgent = entry.userAgent,
            ),
        )
    }

    override fun existsByJtiAndAction(
        jti: String,
        action: TokenAction,
    ): Boolean = jpaRepository.existsByTokenJtiAndAction(jti, action.name)
}
