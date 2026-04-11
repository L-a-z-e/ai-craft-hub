package com.aicrafthub.notification.application.dto.shared

import com.aicrafthub.notification.domain.model.notification.NotificationType
import java.util.UUID

/**
 * 알림 발송 커맨드.
 */
data class SendNotificationCommand(
    val userId: UUID,
    val type: NotificationType,
    val title: String,
    val message: String,
    val referenceId: String? = null,
    val referenceType: String? = null,
    val actionUrl: String? = null,
)
