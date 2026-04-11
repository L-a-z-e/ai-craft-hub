package com.aicrafthub.subscription.adapter.inbound.web.subscription.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank

@Schema(description = "구독 신청 요청")
data class SubscribeRequest(
    @field:NotBlank
    @Schema(description = "TossPayments 인증 키", example = "auth_abc123")
    val authKey: String,
    @field:NotBlank
    @Schema(description = "고객 키", example = "customer_abc123")
    val customerKey: String,
)
