package com.aicrafthub.payment.application.dto.shared

import java.math.BigDecimal
import java.util.UUID

/**
 * 결제 생성 커맨드.
 */
data class CreatePaymentCommand(
    val skillId: UUID,
    val amount: BigDecimal,
    val skillAuthorId: UUID,
)

/**
 * 결제 승인 커맨드. PG사 콜백으로 전달받은 정보를 담는다.
 */
data class ConfirmPaymentCommand(
    val orderId: String,
    val paymentKey: String,
    val amount: BigDecimal,
)

/**
 * 환불 커맨드.
 */
data class RefundCommand(
    val orderId: String,
    val reason: String? = null,
)
