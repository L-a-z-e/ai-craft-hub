package com.aicrafthub.subscription.adapter.outbound.persistence

import com.aicrafthub.subscription.domain.model.Subscription
import com.aicrafthub.subscription.domain.model.SubscriptionId
import com.aicrafthub.subscription.domain.model.SubscriptionStatus

fun SubscriptionJpaEntity.toDomain(): Subscription =
    Subscription(
        id = SubscriptionId(id),
        userId = userId,
        billingKey = billingKey,
        status =
            runCatching {
                SubscriptionStatus.valueOf(status)
            }.getOrElse { throw IllegalStateException("잘못된 구독 상태: $status") },
        plan = plan,
        currentPeriodStart = currentPeriodStart,
        currentPeriodEnd = currentPeriodEnd,
        cancelledAt = cancelledAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

fun Subscription.toJpaEntity(): SubscriptionJpaEntity =
    SubscriptionJpaEntity(
        id = id.value,
        userId = userId,
        billingKey = billingKey,
        status = status.name,
        plan = plan,
        currentPeriodStart = currentPeriodStart,
        currentPeriodEnd = currentPeriodEnd,
        cancelledAt = cancelledAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
