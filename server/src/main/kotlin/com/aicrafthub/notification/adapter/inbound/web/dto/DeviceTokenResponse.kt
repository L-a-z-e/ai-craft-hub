package com.aicrafthub.notification.adapter.inbound.web.dto

import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID

/**
 * 디바이스 토큰 응답 DTO.
 */
@Schema(description = "디바이스 토큰 응답")
data class DeviceTokenResponse(
    @Schema(description = "디바이스 토큰 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    val id: UUID,
    @Schema(description = "푸시 토큰", example = "ExponentPushToken[xxxx]")
    val token: String,
    @Schema(description = "디바이스 플랫폼", example = "IOS")
    val platform: String,
)
