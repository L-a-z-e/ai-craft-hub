package com.aicrafthub.notification.application.port.inbound.devicetoken

import com.aicrafthub.notification.domain.model.devicetoken.DevicePlatform
import com.aicrafthub.notification.domain.model.devicetoken.DeviceToken
import java.util.UUID

/**
 * 디바이스 토큰 등록 유스케이스.
 */
interface RegisterDeviceTokenUseCase {
    fun register(
        userId: UUID,
        token: String,
        platform: DevicePlatform,
    ): DeviceToken
}
