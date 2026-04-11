package com.aicrafthub.notification.application.port.inbound.notification

import java.util.UUID

/**
 * 알림 읽음 처리 유스케이스.
 */
interface MarkNotificationReadUseCase {
    fun markAsRead(
        notificationId: UUID,
        userId: UUID,
    )

    fun markAllAsRead(userId: UUID)
}
