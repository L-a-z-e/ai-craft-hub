package com.aicrafthub.subscription.application.port.inbound.subscription

import com.aicrafthub.subscription.application.dto.shared.SubscriptionResult
import java.util.UUID

interface CancelSubscriptionUseCase {
    fun cancel(userId: UUID): SubscriptionResult
}
