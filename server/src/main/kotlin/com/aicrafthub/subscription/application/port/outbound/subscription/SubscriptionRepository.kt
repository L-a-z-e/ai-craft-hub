package com.aicrafthub.subscription.application.port.outbound.subscription

import com.aicrafthub.subscription.domain.model.subscription.Subscription
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionId
import java.time.Instant
import java.util.UUID

interface SubscriptionRepository {
    fun save(subscription: Subscription): Subscription

    fun findById(id: SubscriptionId): Subscription?

    fun findByUserId(userId: UUID): Subscription?

    fun findActiveByUserId(userId: UUID): Subscription?

    /** 갱신 대상 구독 조회 (currentPeriodEnd < before AND status = ACTIVE). */
    fun findDueForRenewal(before: Instant): List<Subscription>

    /** 취소된 구독 중 기간 만료된 것 조회 (currentPeriodEnd < before AND status = CANCELLED). */
    fun findExpiredCancelled(before: Instant): List<Subscription>
}
