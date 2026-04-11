package com.aicrafthub.subscription.adapter.outbound.persistence.subscription

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.math.BigDecimal
import java.time.Instant

@Entity
@Table(name = "subscription_payment_logs")
class SubscriptionPaymentLogJpaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,
    @Column(name = "subscription_id", nullable = false)
    val subscriptionId: Long,
    @Column(name = "pg_order_id", nullable = false, length = 64)
    val pgOrderId: String,
    @Column(nullable = false, columnDefinition = "numeric(12,2)")
    val amount: BigDecimal,
    @Column(nullable = false, length = 20)
    val status: String,
    @Column(name = "pg_provider", length = 30)
    val pgProvider: String? = null,
    @Column(length = 10)
    val currency: String = "KRW",
    @Column(name = "payment_key", length = 200)
    val paymentKey: String? = null,
    @Column(name = "failure_reason", columnDefinition = "TEXT")
    val failureReason: String? = null,
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "psp_raw_data", columnDefinition = "jsonb")
    val pspRawData: String? = null,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
)
