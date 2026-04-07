package com.aicrafthub.common.domain.event

import java.time.Instant
import java.util.UUID

/**
 * 구독 활성화 이벤트. 구독 생성 또는 갱신 시 발행.
 */
data class SubscriptionActivatedEvent(
    val userId: UUID,
    val subscriptionId: UUID,
    val plan: String,
    val periodEnd: Instant,
    override val occurredAt: Instant = Instant.now(),
) : DomainEvent
