package com.aicrafthub.subscription.domain.model.subscription

import java.math.BigDecimal
import java.time.Instant

/**
 * 구독 결제 로그. 매월 자동 결제 시도 결과를 기록한다.
 */
data class SubscriptionPaymentLog(
    val id: Long = 0L,
    val subscriptionId: SubscriptionId,
    val pgOrderId: String,
    val amount: BigDecimal,
    val status: PaymentLogStatus,
    val pgProvider: String? = null,
    val currency: String = "KRW",
    val paymentKey: String? = null,
    val failureReason: String? = null,
    val pspRawData: String? = null,
    val createdAt: Instant = Instant.now(),
) {
    companion object {
        fun success(
            subscriptionId: SubscriptionId,
            pgOrderId: String,
            amount: BigDecimal,
            paymentKey: String,
            pgProvider: String? = null,
            currency: String = "KRW",
            pspRawData: String? = null,
        ): SubscriptionPaymentLog =
            SubscriptionPaymentLog(
                subscriptionId = subscriptionId,
                pgOrderId = pgOrderId,
                amount = amount,
                status = PaymentLogStatus.SUCCESS,
                pgProvider = pgProvider,
                currency = currency,
                paymentKey = paymentKey,
                pspRawData = pspRawData,
            )

        fun failure(
            subscriptionId: SubscriptionId,
            pgOrderId: String,
            amount: BigDecimal,
            reason: String,
            pgProvider: String? = null,
            currency: String = "KRW",
        ): SubscriptionPaymentLog =
            SubscriptionPaymentLog(
                subscriptionId = subscriptionId,
                pgOrderId = pgOrderId,
                amount = amount,
                status = PaymentLogStatus.FAILED,
                pgProvider = pgProvider,
                currency = currency,
                failureReason = reason,
            )
    }
}

enum class PaymentLogStatus {
    SUCCESS,
    FAILED,
}
