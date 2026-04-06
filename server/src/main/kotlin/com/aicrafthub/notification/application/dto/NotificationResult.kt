package com.aicrafthub.notification.application.dto

import com.aicrafthub.notification.domain.model.Notification
import java.time.Instant
import java.util.UUID

/**
 * 알림 조회 결과.
 */
data class NotificationResult(
    val id: UUID,
    val userId: UUID,
    val type: String,
    val title: String,
    val message: String,
    val referenceId: UUID?,
    val referenceType: String?,
    val isRead: Boolean,
    val createdAt: Instant,
) {
    companion object {
        fun from(notification: Notification): NotificationResult =
            NotificationResult(
                id = notification.id.value,
                userId = notification.userId,
                type = notification.type.name,
                title = notification.title,
                message = notification.message,
                referenceId = notification.referenceId,
                referenceType = notification.referenceType,
                isRead = notification.isRead,
                createdAt = notification.createdAt,
            )
    }
}
