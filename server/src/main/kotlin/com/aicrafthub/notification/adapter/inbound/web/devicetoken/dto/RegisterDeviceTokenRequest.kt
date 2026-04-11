package com.aicrafthub.notification.adapter.inbound.web.devicetoken.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

/**
 * 디바이스 토큰 등록 요청 DTO.
 */
@Schema(description = "디바이스 토큰 등록 요청")
data class RegisterDeviceTokenRequest(
    @field:NotBlank
    @field:Size(max = 500)
    @Schema(description = "Expo 푸시 토큰", example = "ExponentPushToken[xxxxxx]")
    val token: String,
    @field:NotBlank
    @Schema(description = "플랫폼", example = "IOS")
    val platform: String,
)
