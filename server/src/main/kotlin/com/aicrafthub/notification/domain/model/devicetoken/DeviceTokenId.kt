package com.aicrafthub.notification.domain.model.devicetoken

/**
 * 디바이스 토큰 식별자. DB 내부 BIGSERIAL PK 기반.
 * 외부에 노출되지 않으므로 Long으로 관리한다.
 */
@JvmInline
value class DeviceTokenId(
    val value: Long,
) {
    companion object {
        fun generate(): DeviceTokenId = DeviceTokenId(0L)
    }

    override fun toString(): String = value.toString()
}
