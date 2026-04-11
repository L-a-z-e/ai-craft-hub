package com.aicrafthub.payment.adapter.outbound.external.payment

import com.aicrafthub.payment.application.port.outbound.payment.PGCancelResult
import com.aicrafthub.payment.application.port.outbound.payment.PGConfirmResult
import com.aicrafthub.payment.application.port.outbound.payment.PGPort
import org.slf4j.LoggerFactory
import java.math.BigDecimal

/**
 * 개발/테스트용 Mock PG Adapter.
 * 사업자 등록 없이 결제 플로우를 검증할 수 있다.
 */
class MockPGAdapter : PGPort {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun confirmPayment(
        paymentKey: String,
        orderId: String,
        amount: BigDecimal,
    ): PGConfirmResult {
        log.info("action=mockConfirmPayment, paymentKey={}, orderId={}, amount={}", paymentKey, orderId, amount)
        return PGConfirmResult(
            paymentKey = paymentKey,
            orderId = orderId,
            status = "DONE",
            method = "카드",
            rawResponse = """{"mock": true, "orderId": "$orderId"}""",
            success = true,
            failureMessage = null,
        )
    }

    override fun cancelPayment(
        paymentKey: String,
        reason: String?,
    ): PGCancelResult {
        log.info("action=mockCancelPayment, paymentKey={}, reason={}", paymentKey, reason)
        return PGCancelResult(
            paymentKey = paymentKey,
            status = "CANCELED",
            success = true,
            failureMessage = null,
        )
    }
}
