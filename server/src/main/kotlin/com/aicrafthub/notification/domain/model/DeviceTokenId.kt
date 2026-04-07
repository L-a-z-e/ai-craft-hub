package com.aicrafthub.notification.domain.model

import java.util.UUID

/**
 * 디바이스 토큰 식별자. UUID 기반.
 */
@JvmInline
value class DeviceTokenId(
    val value: UUID,
) {
    companion object {
        fun generate(): DeviceTokenId = DeviceTokenId(UUID.randomUUID())

        fun from(value: String): DeviceTokenId = DeviceTokenId(UUID.fromString(value))
    }

    override fun toString(): String = value.toString()
}
