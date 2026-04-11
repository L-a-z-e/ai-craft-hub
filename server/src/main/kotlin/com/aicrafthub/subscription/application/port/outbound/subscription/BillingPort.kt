package com.aicrafthub.subscription.application.port.outbound.subscription

import java.math.BigDecimal

/**
 * PG사 빌링키(정기결제) 연동 포트.
 */
interface BillingPort {
    /** 빌링키를 발급한다 (카드 인증 후). */
    fun issueBillingKey(
        authKey: String,
        customerKey: String,
    ): BillingKeyResult

    /** 빌링키로 결제를 요청한다. */
    fun chargeBilling(
        billingKey: String,
        orderId: String,
        amount: BigDecimal,
        orderName: String,
    ): BillingChargeResult
}

data class BillingKeyResult(
    val billingKey: String,
    val cardCompany: String?,
    val cardNumber: String?,
    val success: Boolean,
    val failureMessage: String?,
)

data class BillingChargeResult(
    val paymentKey: String,
    val orderId: String,
    val status: String,
    val success: Boolean,
    val failureMessage: String?,
)
