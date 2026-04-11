package com.aicrafthub.notification.application.port.outbound.notification

import com.aicrafthub.notification.domain.model.notification.Notification
import com.aicrafthub.notification.domain.model.notification.NotificationId
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.util.UUID

/**
 * 알림 저장소 포트.
 */
interface NotificationRepository {
    fun save(notification: Notification): Notification

    fun findById(id: NotificationId): Notification?

    fun findByUserId(
        userId: UUID,
        pageable: Pageable,
    ): Page<Notification>

    fun countUnreadByUserId(userId: UUID): Long

    fun markAllAsRead(userId: UUID)
}
