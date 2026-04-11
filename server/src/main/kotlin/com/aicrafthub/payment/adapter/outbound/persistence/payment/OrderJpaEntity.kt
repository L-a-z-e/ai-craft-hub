package com.aicrafthub.payment.adapter.outbound.persistence.payment

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/**
 * 결제 주문(orders 테이블) JPA 엔티티.
 * V40 마이그레이션으로 transactions → orders 로 리네이밍.
 */
@Entity
@Table(name = "orders")
class OrderJpaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,
    @Column(name = "public_id", nullable = false, unique = true)
    val publicId: UUID = UUID.randomUUID(),
    @Column(name = "buyer_id", nullable = false)
    val buyerId: Long,
    @Column(name = "skill_id", nullable = false)
    val skillId: Long,
    @Column(name = "pg_order_id", nullable = false, length = 64)
    val pgOrderId: String,
    @Column(nullable = false, columnDefinition = "numeric(19,4)")
    val amount: BigDecimal,
    @Column(nullable = false, length = 3)
    val currency: String = "KRW",
    @Column(nullable = false, length = 20)
    val status: String,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
