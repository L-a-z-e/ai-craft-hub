package com.aicrafthub.subscription.application.port.outbound.subscription

import com.aicrafthub.subscription.domain.model.subscription.SubscriptionId
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionPaymentLog

interface SubscriptionPaymentLogRepository {
    fun save(log: SubscriptionPaymentLog): SubscriptionPaymentLog

    fun findBySubscriptionId(subscriptionId: SubscriptionId): List<SubscriptionPaymentLog>
}
