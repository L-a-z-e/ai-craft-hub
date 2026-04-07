package com.aicrafthub.subscription.adapter.outbound.persistence

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.time.Instant
import java.util.UUID

interface SubscriptionJpaRepository : JpaRepository<SubscriptionJpaEntity, UUID> {
    fun findByUserId(userId: UUID): SubscriptionJpaEntity?

    fun findByUserIdAndStatus(
        userId: UUID,
        status: String,
    ): SubscriptionJpaEntity?

    @Query("SELECT s FROM SubscriptionJpaEntity s WHERE s.status = 'ACTIVE' AND s.currentPeriodEnd < :before")
    fun findDueForRenewal(before: Instant): List<SubscriptionJpaEntity>

    @Query("SELECT s FROM SubscriptionJpaEntity s WHERE s.status = 'CANCELLED' AND s.currentPeriodEnd < :before")
    fun findExpiredCancelled(before: Instant): List<SubscriptionJpaEntity>
}
