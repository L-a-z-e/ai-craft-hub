package com.aicrafthub.subscription.domain.model.subscription

import java.util.UUID

@JvmInline
value class SubscriptionId(
    val value: UUID,
) {
    companion object {
        fun generate(): SubscriptionId = SubscriptionId(UUID.randomUUID())

        fun from(value: String): SubscriptionId = SubscriptionId(UUID.fromString(value))
    }
}
