package com.aicrafthub.subscription.application.port.inbound

import com.aicrafthub.subscription.application.dto.SubscribeCommand
import com.aicrafthub.subscription.application.dto.SubscriptionResult
import java.util.UUID

interface SubscribeUseCase {
    fun subscribe(
        command: SubscribeCommand,
        userId: UUID,
    ): SubscriptionResult
}
