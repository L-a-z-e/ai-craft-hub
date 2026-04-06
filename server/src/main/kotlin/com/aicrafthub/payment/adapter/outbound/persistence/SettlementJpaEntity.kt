package com.aicrafthub.payment.adapter.outbound.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/**
 * 정산 기록 JPA 엔티티.
 */
@Entity
@Table(name = "settlements")
class SettlementJpaEntity(
    @Id
    val id: UUID,
    @Column(name = "seller_id", nullable = false)
    val sellerId: UUID,
    @Column(name = "transaction_id", nullable = false)
    val transactionId: UUID,
    @Column(name = "gross_amount", nullable = false, columnDefinition = "numeric(12,2)")
    val grossAmount: BigDecimal,
    @Column(name = "fee_amount", nullable = false, columnDefinition = "numeric(12,2)")
    val feeAmount: BigDecimal,
    @Column(name = "net_amount", nullable = false, columnDefinition = "numeric(12,2)")
    val netAmount: BigDecimal,
    @Column(nullable = false, length = 20)
    val status: String,
    @Column(name = "settled_at")
    val settledAt: Instant? = null,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
