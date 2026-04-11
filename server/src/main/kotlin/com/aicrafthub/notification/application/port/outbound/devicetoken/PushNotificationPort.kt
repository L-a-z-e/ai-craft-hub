package com.aicrafthub.notification.application.port.outbound.devicetoken

import java.util.UUID

/**
 * 모바일 푸시 알림 전송 포트.
 */
interface PushNotificationPort {
    fun sendToUser(
        userId: UUID,
        title: String,
        message: String,
        data: Map<String, String> = emptyMap(),
    )
}
