package com.aicrafthub.notification.adapter.outbound.persistence.devicetoken

import com.aicrafthub.notification.application.port.outbound.devicetoken.DeviceTokenRepository
import com.aicrafthub.notification.domain.model.devicetoken.DeviceToken
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

/**
 * 디바이스 토큰 저장소 어댑터.
 */
@Repository
class DeviceTokenRepositoryAdapter(
    private val jpaRepository: DeviceTokenJpaRepository,
    private val jdbcTemplate: JdbcTemplate,
    private val deviceTokenMapper: DeviceTokenMapper,
) : DeviceTokenRepository {
    override fun save(deviceToken: DeviceToken): DeviceToken {
        val internalUserId = resolveUserInternalId(deviceToken.userId) ?: 0L
        val entity = with(deviceTokenMapper) { deviceToken.toJpaEntity(internalUserId) }
        val saved = jpaRepository.save(entity)
        return with(deviceTokenMapper) { saved.toDomain(deviceToken.userId) }
    }

    override fun findByUserId(userId: UUID): List<DeviceToken> {
        val internalUserId = resolveUserInternalId(userId) ?: return emptyList()
        return jpaRepository.findByUserId(internalUserId).map { with(deviceTokenMapper) { it.toDomain(userId) } }
    }

    override fun findByToken(token: String): DeviceToken? {
        val entity = jpaRepository.findByToken(token) ?: return null
        val userPublicId = resolveUserPublicId(entity.userId) ?: return null
        return with(deviceTokenMapper) { entity.toDomain(userPublicId) }
    }

    override fun deleteByToken(token: String) {
        jpaRepository.deleteByToken(token)
    }

    override fun deleteByUserIdAndToken(
        userId: UUID,
        token: String,
    ) {
        val internalUserId = resolveUserInternalId(userId) ?: return
        jpaRepository.deleteByUserIdAndToken(internalUserId, token)
    }

    /** users.public_id(UUID) → users.id(Long) 조회 */
    private fun resolveUserInternalId(userId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM users WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                userId,
            ).firstOrNull()

    /** users.id(Long) → users.public_id(UUID) 조회 */
    private fun resolveUserPublicId(userInternalId: Long): UUID? =
        jdbcTemplate
            .query(
                "SELECT public_id FROM users WHERE id = ?",
                { rs, _ -> rs.getObject("public_id", UUID::class.java) },
                userInternalId,
            ).firstOrNull()
}
