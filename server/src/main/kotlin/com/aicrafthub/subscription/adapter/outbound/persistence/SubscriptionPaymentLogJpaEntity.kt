package com.aicrafthub.subscription.adapter.outbound.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "subscription_payment_logs")
class SubscriptionPaymentLogJpaEntity(
    @Id
    val id: UUID,
    @Column(name = "subscription_id", nullable = false)
    val subscriptionId: UUID,
    @Column(name = "order_id", nullable = false, length = 64)
    val orderId: String,
    @Column(nullable = false, columnDefinition = "numeric(12,2)")
    val amount: BigDecimal,
    @Column(nullable = false, length = 20)
    val status: String,
    @Column(name = "payment_key", length = 200)
    val paymentKey: String? = null,
    @Column(name = "failure_reason", columnDefinition = "TEXT")
    val failureReason: String? = null,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
)
