package com.aicrafthub.subscription.adapter.outbound.persistence

import org.springframework.data.jpa.repository.JpaRepository

interface SubscriptionPaymentLogJpaRepository : JpaRepository<SubscriptionPaymentLogJpaEntity, Long> {
    fun findBySubscriptionIdOrderByCreatedAtDesc(subscriptionId: Long): List<SubscriptionPaymentLogJpaEntity>
}
