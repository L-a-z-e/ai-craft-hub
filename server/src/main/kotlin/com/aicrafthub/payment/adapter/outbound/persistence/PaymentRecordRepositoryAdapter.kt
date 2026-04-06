package com.aicrafthub.payment.adapter.outbound.persistence

import com.aicrafthub.payment.application.port.outbound.PaymentRecordRepository
import com.aicrafthub.payment.domain.model.PaymentRecord
import com.aicrafthub.payment.domain.model.TransactionId
import org.springframework.stereotype.Repository

/**
 * PG사 결제 기록 저장소 Adapter. PaymentRecordRepository 포트를 구현한다.
 */
@Repository
class PaymentRecordRepositoryAdapter(
    private val jpaRepository: PaymentRecordJpaRepository,
) : PaymentRecordRepository {
    override fun save(paymentRecord: PaymentRecord): PaymentRecord {
        val entity = paymentRecord.toJpaEntity()
        val saved = jpaRepository.save(entity)
        return saved.toDomain()
    }

    override fun findByTransactionId(transactionId: TransactionId): PaymentRecord? {
        val entity = jpaRepository.findByTransactionId(transactionId.value) ?: return null
        return entity.toDomain()
    }
}
