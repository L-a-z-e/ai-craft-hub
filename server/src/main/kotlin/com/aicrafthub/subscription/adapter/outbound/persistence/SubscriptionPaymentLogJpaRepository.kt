package com.aicrafthub.subscription.adapter.outbound.persistence

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface SubscriptionPaymentLogJpaRepository : JpaRepository<SubscriptionPaymentLogJpaEntity, UUID> {
    fun findBySubscriptionIdOrderByCreatedAtDesc(subscriptionId: UUID): List<SubscriptionPaymentLogJpaEntity>
}
