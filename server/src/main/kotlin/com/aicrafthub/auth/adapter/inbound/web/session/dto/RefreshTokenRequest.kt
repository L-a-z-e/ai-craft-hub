package com.aicrafthub.auth.adapter.inbound.web.session.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank

@Schema(description = "리프레시 토큰 요청 (모바일 클라이언트용)")
data class RefreshTokenRequest(
    @field:NotBlank
    @Schema(description = "리프레시 토큰", example = "eyJhbGciOiJSUzI1NiJ9...")
    val refreshToken: String,
)
