package com.aicrafthub.subscription.adapter.outbound.persistence.subscription

import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Query
import java.time.Instant
import java.util.UUID

interface SubscriptionJpaRepository : JpaRepository<SubscriptionJpaEntity, Long> {
    fun findByPublicId(publicId: UUID): SubscriptionJpaEntity?

    fun findByUserId(userId: Long): SubscriptionJpaEntity?

    fun findByUserIdAndStatus(
        userId: Long,
        status: String,
    ): SubscriptionJpaEntity?

    @Query(
        """
        SELECT s FROM SubscriptionJpaEntity s
        WHERE s.currentPeriodEnd < :before
          AND (s.nextRetryAt IS NULL OR s.nextRetryAt <= :before)
          AND s.status IN ('ACTIVE', 'PAST_DUE')
        """,
    )
    fun findDueForRenewal(before: Instant): List<SubscriptionJpaEntity>

    @Query("SELECT s FROM SubscriptionJpaEntity s WHERE s.status = 'CANCELLED' AND s.currentPeriodEnd < :before")
    fun findExpiredCancelled(before: Instant): List<SubscriptionJpaEntity>
}
