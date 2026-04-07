package com.aicrafthub.subscription.adapter.outbound.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "subscriptions")
class SubscriptionJpaEntity(
    @Id
    val id: UUID,
    @Column(name = "user_id", nullable = false)
    val userId: UUID,
    @Column(name = "billing_key", nullable = false)
    val billingKey: String,
    @Column(nullable = false, length = 20)
    val status: String,
    @Column(nullable = false, length = 20)
    val plan: String,
    @Column(name = "current_period_start", nullable = false)
    val currentPeriodStart: Instant,
    @Column(name = "current_period_end", nullable = false)
    val currentPeriodEnd: Instant,
    @Column(name = "cancelled_at")
    val cancelledAt: Instant? = null,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
