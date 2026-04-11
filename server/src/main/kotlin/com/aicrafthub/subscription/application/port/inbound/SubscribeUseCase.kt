package com.aicrafthub.subscription.application.port.inbound

import com.aicrafthub.subscription.application.dto.shared.SubscribeCommand
import com.aicrafthub.subscription.application.dto.shared.SubscriptionResult
import java.util.UUID

interface SubscribeUseCase {
    fun subscribe(
        command: SubscribeCommand,
        userId: UUID,
    ): SubscriptionResult
}
