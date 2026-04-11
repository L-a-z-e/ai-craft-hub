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
 * 환불 JPA 엔티티.
 * V40 마이그레이션으로 신규 추가된 refunds 테이블.
 */
@Entity
@Table(name = "refunds")
class RefundJpaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,
    @Column(name = "public_id", nullable = false, unique = true)
    val publicId: UUID = UUID.randomUUID(),
    @Column(name = "order_id", nullable = false)
    val orderId: Long,
    @Column(nullable = false, columnDefinition = "numeric(19,4)")
    val amount: BigDecimal,
    @Column(nullable = false, length = 3)
    val currency: String = "KRW",
    @Column(length = 1000)
    val reason: String? = null,
    @Column(nullable = false, length = 20)
    val status: String = "REQUESTED",
    @Column(name = "refunded_at")
    val refundedAt: Instant? = null,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
