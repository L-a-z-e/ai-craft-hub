package com.aicrafthub.common.domain.event

import java.time.Instant
import java.util.UUID

/**
 * 구독 만료 이벤트. 기간 종료 또는 결제 실패 시 발행.
 */
data class SubscriptionExpiredEvent(
    val userId: UUID,
    val subscriptionId: UUID,
    override val occurredAt: Instant = Instant.now(),
) : DomainEvent
