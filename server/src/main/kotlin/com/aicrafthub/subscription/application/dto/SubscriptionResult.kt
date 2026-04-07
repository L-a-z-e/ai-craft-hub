package com.aicrafthub.subscription.application.dto

import com.aicrafthub.subscription.domain.model.Subscription
import com.aicrafthub.subscription.domain.model.SubscriptionStatus
import java.time.Instant
import java.util.UUID

data class SubscriptionResult(
    val id: UUID,
    val userId: UUID,
    val status: SubscriptionStatus,
    val plan: String,
    val currentPeriodStart: Instant,
    val currentPeriodEnd: Instant,
    val cancelledAt: Instant?,
    val createdAt: Instant,
) {
    companion object {
        fun from(subscription: Subscription): SubscriptionResult =
            SubscriptionResult(
                id = subscription.id.value,
                userId = subscription.userId,
                status = subscription.status,
                plan = subscription.plan,
                currentPeriodStart = subscription.currentPeriodStart,
                currentPeriodEnd = subscription.currentPeriodEnd,
                cancelledAt = subscription.cancelledAt,
                createdAt = subscription.createdAt,
            )
    }
}
