package com.aicrafthub.payment.adapter.outbound.persistence.payment

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.Instant

/**
 * PG사 결제 주문 기록(payment_orders 테이블) JPA 엔티티.
 * V40 마이그레이션으로 payment_records → payment_orders 로 리네이밍.
 */
@Entity
@Table(name = "payment_orders")
class PaymentOrderJpaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,
    @Column(name = "order_id", nullable = false)
    val orderId: Long,
    @Column(name = "payment_key", nullable = false, length = 200)
    val paymentKey: String,
    @Column(name = "pg_provider", nullable = false, length = 30)
    val pgProvider: String,
    @Column(length = 30)
    val method: String? = null,
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "raw_response", columnDefinition = "jsonb")
    val rawResponse: String? = null,
    @Column(name = "confirmed_at")
    val confirmedAt: Instant? = null,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
