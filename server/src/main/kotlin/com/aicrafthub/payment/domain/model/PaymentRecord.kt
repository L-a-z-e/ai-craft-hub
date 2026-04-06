package com.aicrafthub.payment.domain.model

import com.aicrafthub.common.domain.model.BaseEntity
import java.time.Instant

/**
 * PG사 결제 기록.
 * 결제 승인 시 PG사로부터 받은 응답 정보를 저장한다.
 */
class PaymentRecord(
    id: PaymentRecordId,
    val transactionId: TransactionId,
    val paymentKey: String,
    val pgProvider: PgProvider = PgProvider.TOSS,
    val method: String? = null,
    val rawResponse: String? = null,
    val confirmedAt: Instant? = null,
    createdAt: Instant = Instant.now(),
    updatedAt: Instant = Instant.now(),
) : BaseEntity<PaymentRecordId>(id, createdAt, updatedAt) {
    companion object {
        /**
         * 새 결제 기록을 생성한다.
         */
        fun create(
            transactionId: TransactionId,
            paymentKey: String,
            method: String? = null,
            rawResponse: String? = null,
        ): PaymentRecord =
            PaymentRecord(
                id = PaymentRecordId.generate(),
                transactionId = transactionId,
                paymentKey = paymentKey,
                confirmedAt = Instant.now(),
                method = method,
                rawResponse = rawResponse,
            )
    }
}
