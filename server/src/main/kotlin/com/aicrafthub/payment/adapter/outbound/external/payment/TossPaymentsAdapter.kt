package com.aicrafthub.payment.adapter.outbound.external.payment

import com.aicrafthub.payment.application.port.outbound.payment.PGCancelResult
import com.aicrafthub.payment.application.port.outbound.payment.PGConfirmResult
import com.aicrafthub.payment.application.port.outbound.payment.PGPort
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
import org.slf4j.LoggerFactory
import org.springframework.web.reactive.function.client.WebClient
import java.math.BigDecimal
import java.time.Duration

/**
 * TossPayments PG 연동 Adapter.
 * WebClient + Resilience4j Circuit Breaker로 장애 격리.
 */
class TossPaymentsAdapter(
    private val tossPaymentsWebClient: WebClient,
    private val tossPaymentsProperties: TossPaymentsProperties,
) : PGPort {
    private val log = LoggerFactory.getLogger(javaClass)

    @CircuitBreaker(name = "tossPayments", fallbackMethod = "fallbackConfirm")
    override fun confirmPayment(
        paymentKey: String,
        orderId: String,
        amount: BigDecimal,
    ): PGConfirmResult {
        val requestBody =
            mapOf(
                "paymentKey" to paymentKey,
                "orderId" to orderId,
                "amount" to amount,
            )

        val response =
            tossPaymentsWebClient
                .post()
                .uri("/v1/payments/confirm")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(String::class.java)
                .timeout(Duration.ofSeconds(tossPaymentsProperties.timeoutSeconds))
                .block()

        log.info("action=confirmPayment, paymentKey={}, orderId={}, status=success", paymentKey, orderId)

        return PGConfirmResult(
            paymentKey = paymentKey,
            orderId = orderId,
            status = "DONE",
            method = null,
            rawResponse = response,
            success = true,
            failureMessage = null,
        )
    }

    @CircuitBreaker(name = "tossPayments", fallbackMethod = "fallbackCancel")
    override fun cancelPayment(
        paymentKey: String,
        reason: String?,
    ): PGCancelResult {
        val requestBody = mapOf("cancelReason" to (reason ?: "사용자 요청에 의한 취소"))

        tossPaymentsWebClient
            .post()
            .uri("/v1/payments/{paymentKey}/cancel", paymentKey)
            .bodyValue(requestBody)
            .retrieve()
            .bodyToMono(String::class.java)
            .timeout(Duration.ofSeconds(tossPaymentsProperties.timeoutSeconds))
            .block()

        log.info("action=cancelPayment, paymentKey={}, status=success", paymentKey)

        return PGCancelResult(
            paymentKey = paymentKey,
            status = "CANCELED",
            success = true,
            failureMessage = null,
        )
    }

    @Suppress("unused")
    private fun fallbackConfirm(
        paymentKey: String,
        orderId: String,
        amount: BigDecimal,
        t: Throwable,
    ): PGConfirmResult {
        log.error("action=confirmPayment, paymentKey={}, orderId={}, error={}", paymentKey, orderId, t.message)
        return PGConfirmResult(
            paymentKey = paymentKey,
            orderId = orderId,
            status = "FAILED",
            method = null,
            rawResponse = null,
            success = false,
            failureMessage = "PG 서비스 일시 장애",
        )
    }

    @Suppress("unused")
    private fun fallbackCancel(
        paymentKey: String,
        reason: String?,
        t: Throwable,
    ): PGCancelResult {
        log.error("action=cancelPayment, paymentKey={}, error={}", paymentKey, t.message)
        return PGCancelResult(
            paymentKey = paymentKey,
            status = "FAILED",
            success = false,
            failureMessage = "PG 서비스 일시 장애",
        )
    }
}
