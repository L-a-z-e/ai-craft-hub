package com.aicrafthub.payment.adapter.outbound.persistence

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

/**
 * PG사 결제 기록 JPA 리포지토리.
 */
interface PaymentRecordJpaRepository : JpaRepository<PaymentRecordJpaEntity, UUID> {
    fun findByTransactionId(transactionId: UUID): PaymentRecordJpaEntity?
}
