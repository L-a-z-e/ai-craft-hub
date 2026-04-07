package com.aicrafthub.subscription.application.port.outbound

import com.aicrafthub.subscription.domain.model.SubscriptionId
import com.aicrafthub.subscription.domain.model.SubscriptionPaymentLog

interface SubscriptionPaymentLogRepository {
    fun save(log: SubscriptionPaymentLog): SubscriptionPaymentLog

    fun findBySubscriptionId(subscriptionId: SubscriptionId): List<SubscriptionPaymentLog>
}
