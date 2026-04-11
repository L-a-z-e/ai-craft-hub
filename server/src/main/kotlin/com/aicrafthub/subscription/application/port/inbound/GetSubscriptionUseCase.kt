package com.aicrafthub.subscription.application.port.inbound

import com.aicrafthub.subscription.application.dto.shared.SubscriptionResult
import com.aicrafthub.subscription.domain.model.SubscriptionPaymentLog
import java.util.UUID

interface GetSubscriptionUseCase {
    fun getByUserId(userId: UUID): SubscriptionResult?

    fun getPaymentLogs(userId: UUID): List<SubscriptionPaymentLog>
}
