package com.aicrafthub.payment.adapter.outbound.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

/**
 * 구매 내역 JPA 엔티티.
 */
@Entity
@Table(name = "purchases")
class PurchaseJpaEntity(
    @Id
    val id: UUID,
    @Column(name = "buyer_id", nullable = false)
    val buyerId: UUID,
    @Column(name = "skill_id", nullable = false)
    val skillId: UUID,
    @Column(name = "transaction_id", nullable = false)
    val transactionId: UUID,
    @Column(name = "purchased_at", nullable = false)
    val purchasedAt: Instant = Instant.now(),
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
