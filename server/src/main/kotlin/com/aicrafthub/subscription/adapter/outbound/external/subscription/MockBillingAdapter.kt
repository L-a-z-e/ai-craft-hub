package com.aicrafthub.subscription.adapter.outbound.external.subscription

import com.aicrafthub.subscription.application.port.outbound.subscription.BillingChargeResult
import com.aicrafthub.subscription.application.port.outbound.subscription.BillingKeyResult
import com.aicrafthub.subscription.application.port.outbound.subscription.BillingPort
import org.slf4j.LoggerFactory
import java.math.BigDecimal
import java.util.UUID

/**
 * 개발/테스트용 Mock Billing Adapter.
 */
class MockBillingAdapter : BillingPort {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun issueBillingKey(
        authKey: String,
        customerKey: String,
    ): BillingKeyResult {
        log.info("action=mockIssueBillingKey, customerKey={}", customerKey)
        return BillingKeyResult(
            billingKey = "mock_billing_${UUID.randomUUID().toString().take(8)}",
            cardCompany = "삼성카드",
            cardNumber = "4321-****-****-1234",
            success = true,
            failureMessage = null,
        )
    }

    override fun chargeBilling(
        billingKey: String,
        orderId: String,
        amount: BigDecimal,
        orderName: String,
    ): BillingChargeResult {
        log.info("action=mockChargeBilling, billingKey={}, orderId={}, amount={}", billingKey, orderId, amount)
        return BillingChargeResult(
            paymentKey = "mock_pk_${UUID.randomUUID().toString().take(8)}",
            orderId = orderId,
            status = "DONE",
            success = true,
            failureMessage = null,
        )
    }
}
