package com.aicrafthub.notification.application.port.inbound.notification

import com.aicrafthub.notification.application.dto.shared.NotificationResult
import org.springframework.data.domain.Page
import java.util.UUID

/**
 * 알림 조회 유스케이스.
 */
interface GetNotificationsUseCase {
    fun getByUserId(
        userId: UUID,
        page: Int,
        size: Int,
    ): Page<NotificationResult>

    fun getUnreadCount(userId: UUID): Long
}
