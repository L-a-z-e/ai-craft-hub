package com.aicrafthub.payment.application.port.outbound.payment

import java.math.BigDecimal

/**
 * PG사(결제 대행) 연동 포트. Adapter(Toss Payments 등)가 구현한다.
 */
interface PGPort {
    /**
     * PG사에 결제 승인을 요청한다.
     */
    fun confirmPayment(
        paymentKey: String,
        orderId: String,
        amount: BigDecimal,
    ): PGConfirmResult

    /**
     * PG사에 결제 취소(환불)를 요청한다.
     */
    fun cancelPayment(
        paymentKey: String,
        reason: String?,
    ): PGCancelResult
}

/**
 * PG사 결제 승인 결과.
 */
data class PGConfirmResult(
    val paymentKey: String,
    val orderId: String,
    val status: String,
    val method: String?,
    val rawResponse: String?,
    val success: Boolean,
    val failureMessage: String?,
)

/**
 * PG사 결제 취소 결과.
 */
data class PGCancelResult(
    val paymentKey: String,
    val status: String,
    val success: Boolean,
    val failureMessage: String?,
)
