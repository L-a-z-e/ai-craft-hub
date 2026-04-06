package com.aicrafthub.payment.domain.event

import com.aicrafthub.common.domain.event.DomainEvent
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/**
 * 결제 승인 완료 이벤트.
 * 결제가 성공적으로 승인되었을 때 발행된다.
 */
data class PaymentConfirmedEvent(
    val transactionId: UUID,
    val buyerId: UUID,
    val skillId: UUID,
    val amount: BigDecimal,
    override val occurredAt: Instant = Instant.now(),
) : DomainEvent
