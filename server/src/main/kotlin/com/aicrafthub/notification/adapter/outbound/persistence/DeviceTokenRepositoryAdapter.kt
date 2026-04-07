package com.aicrafthub.notification.adapter.outbound.persistence

import com.aicrafthub.notification.application.port.outbound.DeviceTokenRepository
import com.aicrafthub.notification.domain.model.DeviceToken
import org.springframework.stereotype.Repository
import java.util.UUID

/**
 * 디바이스 토큰 저장소 어댑터.
 */
@Repository
class DeviceTokenRepositoryAdapter(
    private val jpaRepository: DeviceTokenJpaRepository,
) : DeviceTokenRepository {
    override fun save(deviceToken: DeviceToken): DeviceToken {
        val entity = deviceToken.toJpaEntity()
        val saved = jpaRepository.save(entity)
        return saved.toDomain()
    }

    override fun findByUserId(userId: UUID): List<DeviceToken> =
        jpaRepository
            .findByUserId(userId)
            .map { it.toDomain() }

    override fun findByToken(token: String): DeviceToken? =
        jpaRepository
            .findByToken(token)
            ?.toDomain()

    override fun deleteByToken(token: String) {
        jpaRepository.deleteByToken(token)
    }

    override fun deleteByUserIdAndToken(
        userId: UUID,
        token: String,
    ) {
        jpaRepository.deleteByUserIdAndToken(userId, token)
    }
}
