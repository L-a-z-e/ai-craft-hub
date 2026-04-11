package com.aicrafthub.notification.application.port.inbound.notification

import com.aicrafthub.notification.application.dto.shared.NotificationResult
import com.aicrafthub.notification.application.dto.shared.SendNotificationCommand

/**
 * 알림 발송 유스케이스.
 */
interface SendNotificationUseCase {
    fun send(command: SendNotificationCommand): NotificationResult
}
