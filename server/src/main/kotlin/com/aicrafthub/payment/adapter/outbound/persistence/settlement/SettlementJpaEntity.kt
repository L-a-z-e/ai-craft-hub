package com.aicrafthub.payment.adapter.outbound.persistence.settlement

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant

/**
 * 정산 기록 JPA 엔티티.
 * V40 마이그레이션으로 transaction_id → order_id, gross_amount → sell_amount, currency 추가, 금액 precision 변경.
 */
@Entity
@Table(name = "settlements")
class SettlementJpaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,
    @Column(name = "seller_id", nullable = false)
    val sellerId: Long,
    @Column(name = "order_id", nullable = false)
    val orderId: Long,
    @Column(name = "sell_amount", nullable = false, columnDefinition = "numeric(19,4)")
    val sellAmount: BigDecimal,
    @Column(name = "fee_amount", nullable = false, columnDefinition = "numeric(19,4)")
    val feeAmount: BigDecimal,
    @Column(name = "net_amount", nullable = false, columnDefinition = "numeric(19,4)")
    val netAmount: BigDecimal,
    @Column(nullable = false, length = 3)
    val currency: String = "KRW",
    @Column(nullable = false, length = 20)
    val status: String,
    @Column(name = "settled_at")
    val settledAt: Instant? = null,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
