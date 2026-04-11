package com.aicrafthub.notification.application.port.outbound.devicetoken

import com.aicrafthub.notification.domain.model.devicetoken.DeviceToken
import java.util.UUID

/**
 * 디바이스 토큰 저장소 포트.
 */
interface DeviceTokenRepository {
    fun save(deviceToken: DeviceToken): DeviceToken

    fun findByUserId(userId: UUID): List<DeviceToken>

    fun findByToken(token: String): DeviceToken?

    fun deleteByToken(token: String)

    fun deleteByUserIdAndToken(
        userId: UUID,
        token: String,
    )
}
