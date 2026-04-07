package com.aicrafthub.notification.application.port.inbound

import java.util.UUID

/**
 * 디바이스 토큰 해제 유스케이스.
 */
interface UnregisterDeviceTokenUseCase {
    fun unregister(
        userId: UUID,
        token: String,
    )
}
