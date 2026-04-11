package com.aicrafthub.notification.application.port.outbound.notification

import com.aicrafthub.notification.application.dto.shared.NotificationResult
import java.util.UUID

/**
 * SSE 실시간 알림 전송 포트.
 */
interface SseEmitterPort {
    fun send(
        userId: UUID,
        notification: NotificationResult,
    )
}
