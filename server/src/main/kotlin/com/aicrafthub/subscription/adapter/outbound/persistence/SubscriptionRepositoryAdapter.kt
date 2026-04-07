package com.aicrafthub.subscription.adapter.outbound.persistence

import com.aicrafthub.subscription.application.port.outbound.SubscriptionRepository
import com.aicrafthub.subscription.domain.model.Subscription
import com.aicrafthub.subscription.domain.model.SubscriptionId
import com.aicrafthub.subscription.domain.model.SubscriptionStatus
import org.springframework.stereotype.Repository
import java.time.Instant
import java.util.UUID

@Repository
class SubscriptionRepositoryAdapter(
    private val jpaRepository: SubscriptionJpaRepository,
) : SubscriptionRepository {
    override fun save(subscription: Subscription): Subscription {
        val saved = jpaRepository.save(subscription.toJpaEntity())
        return saved.toDomain()
    }

    override fun findById(id: SubscriptionId): Subscription? = jpaRepository.findById(id.value).orElse(null)?.toDomain()

    override fun findByUserId(userId: UUID): Subscription? = jpaRepository.findByUserId(userId)?.toDomain()

    override fun findActiveByUserId(userId: UUID): Subscription? =
        jpaRepository.findByUserIdAndStatus(userId, SubscriptionStatus.ACTIVE.name)?.toDomain()

    override fun findDueForRenewal(before: Instant): List<Subscription> =
        jpaRepository.findDueForRenewal(before).map { it.toDomain() }

    override fun findExpiredCancelled(before: Instant): List<Subscription> =
        jpaRepository.findExpiredCancelled(before).map { it.toDomain() }
}
