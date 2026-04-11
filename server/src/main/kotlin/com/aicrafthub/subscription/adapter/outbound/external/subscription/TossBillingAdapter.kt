package com.aicrafthub.subscription.adapter.outbound.external.subscription

import com.aicrafthub.subscription.application.port.outbound.subscription.BillingChargeResult
import com.aicrafthub.subscription.application.port.outbound.subscription.BillingKeyResult
import com.aicrafthub.subscription.application.port.outbound.subscription.BillingPort
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
import org.slf4j.LoggerFactory
import org.springframework.web.reactive.function.client.WebClient
import java.math.BigDecimal
import java.time.Duration

/**
 * TossPayments 빌링키(정기결제) Adapter.
 * WebClient + Resilience4j Circuit Breaker로 장애 격리.
 */
class TossBillingAdapter(
    private val tossPaymentsWebClient: WebClient,
    private val timeoutSeconds: Long,
) : BillingPort {
    private val log = LoggerFactory.getLogger(javaClass)

    @CircuitBreaker(name = "tossPayments", fallbackMethod = "fallbackIssueBillingKey")
    override fun issueBillingKey(
        authKey: String,
        customerKey: String,
    ): BillingKeyResult {
        val requestBody =
            mapOf(
                "authKey" to authKey,
                "customerKey" to customerKey,
            )

        val response =
            tossPaymentsWebClient
                .post()
                .uri("/v1/billing/authorizations/issue")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map::class.java)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .block()!!

        val billingKey = response["billingKey"] as String
        val card = response["card"] as? Map<*, *>

        log.info("action=issueBillingKey, customerKey={}, status=success", customerKey)

        return BillingKeyResult(
            billingKey = billingKey,
            cardCompany = card?.get("issuerCode") as? String,
            cardNumber = card?.get("number") as? String,
            success = true,
            failureMessage = null,
        )
    }

    @CircuitBreaker(name = "tossPayments", fallbackMethod = "fallbackChargeBilling")
    override fun chargeBilling(
        billingKey: String,
        orderId: String,
        amount: BigDecimal,
        orderName: String,
    ): BillingChargeResult {
        val requestBody =
            mapOf(
                "orderId" to orderId,
                "amount" to amount,
                "orderName" to orderName,
                "customerKey" to billingKey,
            )

        val response =
            tossPaymentsWebClient
                .post()
                .uri("/v1/billing/{billingKey}", billingKey)
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(Map::class.java)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .block()!!

        val paymentKey = response["paymentKey"] as String

        log.info("action=chargeBilling, orderId={}, status=success", orderId)

        return BillingChargeResult(
            paymentKey = paymentKey,
            orderId = orderId,
            status = "DONE",
            success = true,
            failureMessage = null,
        )
    }

    @Suppress("unused")
    private fun fallbackIssueBillingKey(
        authKey: String,
        customerKey: String,
        t: Throwable,
    ): BillingKeyResult {
        log.error("action=issueBillingKey, customerKey={}, error={}", customerKey, t.message)
        return BillingKeyResult(
            billingKey = "",
            cardCompany = null,
            cardNumber = null,
            success = false,
            failureMessage = "PG 서비스 일시 장애",
        )
    }

    @Suppress("unused")
    private fun fallbackChargeBilling(
        billingKey: String,
        orderId: String,
        amount: BigDecimal,
        orderName: String,
        t: Throwable,
    ): BillingChargeResult {
        log.error("action=chargeBilling, orderId={}, error={}", orderId, t.message)
        return BillingChargeResult(
            paymentKey = "",
            orderId = orderId,
            status = "FAILED",
            success = false,
            failureMessage = "PG 서비스 일시 장애",
        )
    }
}
