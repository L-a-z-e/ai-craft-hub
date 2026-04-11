package com.aicrafthub.notification.adapter.inbound.web.devicetoken.dto

import io.swagger.v3.oas.annotations.media.Schema

/**
 * 디바이스 토큰 응답 DTO.
 */
@Schema(description = "디바이스 토큰 응답")
data class DeviceTokenResponse(
    @Schema(description = "디바이스 토큰 내부 ID", example = "1")
    val id: Long,
    @Schema(description = "푸시 토큰", example = "ExponentPushToken[xxxx]")
    val token: String,
    @Schema(description = "디바이스 플랫폼", example = "IOS")
    val platform: String,
)
