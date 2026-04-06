package com.aicrafthub.notification.adapter.outbound.persistence

import com.aicrafthub.notification.application.port.outbound.NotificationRepository
import com.aicrafthub.notification.domain.model.Notification
import com.aicrafthub.notification.domain.model.NotificationId
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Repository
import java.util.UUID

/**
 * 알림 저장소 어댑터.
 */
@Repository
class NotificationRepositoryAdapter(
    private val jpaRepository: NotificationJpaRepository,
) : NotificationRepository {
    override fun save(notification: Notification): Notification {
        val entity = notification.toJpaEntity()
        val saved = jpaRepository.save(entity)
        return saved.toDomain()
    }

    override fun findById(id: NotificationId): Notification? =
        jpaRepository
            .findById(id.value)
            .map { it.toDomain() }
            .orElse(null)

    override fun findByUserId(
        userId: UUID,
        pageable: Pageable,
    ): Page<Notification> =
        jpaRepository
            .findByUserId(userId, pageable)
            .map { it.toDomain() }

    override fun countUnreadByUserId(userId: UUID): Long = jpaRepository.countByUserIdAndIsReadFalse(userId)

    override fun markAllAsRead(userId: UUID) {
        jpaRepository.markAllAsRead(userId)
    }
}
