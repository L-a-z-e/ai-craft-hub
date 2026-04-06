package com.aicrafthub.payment.application.port.outbound

import com.aicrafthub.payment.domain.model.PaymentRecord
import com.aicrafthub.payment.domain.model.TransactionId

/**
 * PG사 결제 기록 저장소. Adapter(JPA 등)가 구현한다.
 */
interface PaymentRecordRepository {
    fun save(paymentRecord: PaymentRecord): PaymentRecord

    fun findByTransactionId(transactionId: TransactionId): PaymentRecord?
}
