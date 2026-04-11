package com.aicrafthub.payment.adapter.outbound.persistence.purchase

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

/**
 * 구매 내역 JPA 엔티티.
 * V40 마이그레이션으로 transaction_id → order_id, status 추가.
 */
@Entity
@Table(name = "purchases")
class PurchaseJpaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,
    @Column(name = "public_id", nullable = false, unique = true)
    val publicId: UUID = UUID.randomUUID(),
    @Column(name = "buyer_id", nullable = false)
    val buyerId: Long,
    @Column(name = "skill_id", nullable = false)
    val skillId: Long,
    @Column(name = "order_id", nullable = false)
    val orderId: Long,
    @Column(nullable = false, length = 15)
    val status: String = "ACTIVE",
    @Column(name = "purchased_at", nullable = false)
    val purchasedAt: Instant = Instant.now(),
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
