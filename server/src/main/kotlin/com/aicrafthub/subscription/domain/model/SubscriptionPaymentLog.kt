package com.aicrafthub.subscription.domain.model

import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/**
 * 구독 결제 로그. 매월 자동 결제 시도 결과를 기록한다.
 */
data class SubscriptionPaymentLog(
    val id: UUID = UUID.randomUUID(),
    val subscriptionId: SubscriptionId,
    val orderId: String,
    val amount: BigDecimal,
    val status: PaymentLogStatus,
    val paymentKey: String? = null,
    val failureReason: String? = null,
    val createdAt: Instant = Instant.now(),
) {
    companion object {
        fun success(
            subscriptionId: SubscriptionId,
            orderId: String,
            amount: BigDecimal,
            paymentKey: String,
        ): SubscriptionPaymentLog =
            SubscriptionPaymentLog(
                subscriptionId = subscriptionId,
                orderId = orderId,
                amount = amount,
                status = PaymentLogStatus.SUCCESS,
                paymentKey = paymentKey,
            )

        fun failure(
            subscriptionId: SubscriptionId,
            orderId: String,
            amount: BigDecimal,
            reason: String,
        ): SubscriptionPaymentLog =
            SubscriptionPaymentLog(
                subscriptionId = subscriptionId,
                orderId = orderId,
                amount = amount,
                status = PaymentLogStatus.FAILED,
                failureReason = reason,
            )
    }
}

enum class PaymentLogStatus {
    SUCCESS,
    FAILED,
}
