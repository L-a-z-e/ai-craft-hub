package com.aicrafthub.subscription.adapter.outbound.persistence.subscription

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "subscriptions")
class SubscriptionJpaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,
    @Column(name = "public_id", nullable = false, unique = true)
    val publicId: UUID = UUID.randomUUID(),
    @Column(name = "user_id", nullable = false)
    val userId: Long,
    @Column(name = "billing_key", nullable = false)
    val billingKey: String,
    @Column(nullable = false, length = 20)
    val status: String,
    @Column(name = "plan_type", nullable = false, length = 20)
    val planType: String,
    @Column(name = "plan_amount", precision = 12, scale = 2)
    val planAmount: BigDecimal? = null,
    @Column(length = 10)
    val currency: String? = null,
    @Column(name = "current_period_start", nullable = false)
    val currentPeriodStart: Instant,
    @Column(name = "current_period_end", nullable = false)
    val currentPeriodEnd: Instant,
    @Column(name = "cancelled_at")
    val cancelledAt: Instant? = null,
    @Column(name = "retry_count", nullable = false)
    val retryCount: Int = 0,
    @Column(name = "next_retry_at")
    val nextRetryAt: Instant? = null,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
