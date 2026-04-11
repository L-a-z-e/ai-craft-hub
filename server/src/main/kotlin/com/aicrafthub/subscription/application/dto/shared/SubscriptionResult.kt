package com.aicrafthub.subscription.application.dto.shared

import com.aicrafthub.subscription.domain.model.subscription.Subscription
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionStatus
import java.time.Instant
import java.util.UUID

data class SubscriptionResult(
    val id: UUID,
    val userId: UUID,
    val status: SubscriptionStatus,
    val planType: String,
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
                planType = subscription.planType,
                currentPeriodStart = subscription.currentPeriodStart,
                currentPeriodEnd = subscription.currentPeriodEnd,
                cancelledAt = subscription.cancelledAt,
                createdAt = subscription.createdAt,
            )
    }
}
