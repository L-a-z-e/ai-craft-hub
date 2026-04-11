package com.aicrafthub.notification.adapter.outbound.persistence.notification

import com.aicrafthub.notification.application.port.outbound.notification.NotificationRepository
import com.aicrafthub.notification.domain.model.notification.Notification
import com.aicrafthub.notification.domain.model.notification.NotificationId
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.time.Instant
import java.util.UUID

/**
 * 알림 저장소 어댑터.
 */
@Repository
class NotificationRepositoryAdapter(
    private val jpaRepository: NotificationJpaRepository,
    private val jdbcTemplate: JdbcTemplate,
    private val notificationMapper: NotificationMapper,
) : NotificationRepository {
    override fun save(notification: Notification): Notification {
        val internalUserId = resolveUserInternalId(notification.userId) ?: 0L
        val entity = with(notificationMapper) { notification.toJpaEntity(internalUserId) }
        val saved = jpaRepository.save(entity)
        return with(notificationMapper) { saved.toDomain(notification.userId) }
    }

    override fun findById(id: NotificationId): Notification? {
        val entity = jpaRepository.findByPublicId(id.value) ?: return null
        val userPublicId = resolveUserPublicId(entity.userId) ?: return null
        return with(notificationMapper) { entity.toDomain(userPublicId) }
    }

    override fun findByUserId(
        userId: UUID,
        pageable: Pageable,
    ): Page<Notification> {
        val internalUserId = resolveUserInternalId(userId) ?: return Page.empty(pageable)
        return jpaRepository
            .findByUserId(
                internalUserId,
                pageable,
            ).map { with(notificationMapper) { it.toDomain(userId) } }
    }

    override fun countUnreadByUserId(userId: UUID): Long {
        val internalUserId = resolveUserInternalId(userId) ?: return 0L
        return jpaRepository.countByUserIdAndReadAtIsNull(internalUserId)
    }

    override fun markAllAsRead(userId: UUID) {
        val internalUserId = resolveUserInternalId(userId) ?: return
        jpaRepository.markAllAsRead(internalUserId, Instant.now())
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
