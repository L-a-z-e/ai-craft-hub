package com.aicrafthub.payment.adapter.outbound.persistence

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

/**
 * 결제 트랜잭션 JPA 리포지토리.
 */
interface TransactionJpaRepository : JpaRepository<TransactionJpaEntity, UUID> {
    fun findByOrderId(orderId: String): TransactionJpaEntity?
}
