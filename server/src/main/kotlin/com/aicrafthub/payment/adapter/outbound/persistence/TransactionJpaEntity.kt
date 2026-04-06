package com.aicrafthub.payment.adapter.outbound.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/**
 * 결제 트랜잭션 JPA 엔티티.
 */
@Entity
@Table(name = "transactions")
class TransactionJpaEntity(
    @Id
    val id: UUID,
    @Column(name = "buyer_id", nullable = false)
    val buyerId: UUID,
    @Column(name = "skill_id", nullable = false)
    val skillId: UUID,
    @Column(name = "order_id", nullable = false, length = 64)
    val orderId: String,
    @Column(nullable = false, columnDefinition = "numeric(12,2)")
    val amount: BigDecimal,
    @Column(nullable = false, length = 20)
    val status: String,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
