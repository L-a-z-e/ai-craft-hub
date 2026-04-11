package com.aicrafthub.payment.adapter.inbound.web.payment.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.DecimalMax
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Positive
import jakarta.validation.constraints.Size
import java.math.BigDecimal
import java.util.UUID

/**
 * 결제 생성 요청.
 */
@Schema(description = "결제 생성 요청")
data class CreatePaymentRequest(
    @field:Schema(description = "스킬 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    val skillId: UUID,
    @field:Schema(description = "결제 금액", example = "5000")
    @field:Positive
    @field:DecimalMax(value = "9999999.9999", inclusive = true)
    val amount: BigDecimal,
)

/**
 * 결제 확인 요청. PG사(TossPayments) 서버사이드 승인용.
 */
@Schema(description = "결제 확인 요청 (서버사이드)")
data class ConfirmPaymentRequest(
    @field:Schema(description = "주문 ID", example = "ORD-20260406-ABC123")
    @field:NotBlank
    val orderId: String,
    @field:Schema(description = "TossPayments paymentKey", example = "tgen_20260406ABC123")
    @field:NotBlank
    val paymentKey: String,
    @field:Schema(description = "결제 금액", example = "5000")
    @field:Positive
    val amount: BigDecimal,
)

/**
 * 환불 요청.
 */
@Schema(description = "환불 요청")
data class RefundRequest(
    @field:Schema(description = "주문 ID", example = "ORD-20260406-ABC123")
    @field:NotBlank
    val orderId: String,
    @field:Schema(description = "환불 사유", example = "스킬 품질 불만족")
    @field:Size(max = 1000)
    val reason: String? = null,
)
