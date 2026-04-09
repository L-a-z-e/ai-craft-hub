package com.aicrafthub.common.domain.event

import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/**
 * 결제 승인 완료 이벤트.
 * 결제가 성공적으로 승인되었을 때 발행된다.
 * 모듈 간 이벤트 공유를 위해 common 패키지에 위치한다.
 */
data class PaymentConfirmedEvent(
    val transactionId: UUID,
    val buyerId: UUID,
    val sellerId: UUID?,
    val skillId: UUID,
    val skillTitle: String,
    val amount: BigDecimal,
    /** ISO 4217 통화 코드. 기본값 KRW로 하위 호환 유지. */
    val currency: String = "KRW",
    override val occurredAt: Instant = Instant.now(),
) : DomainEvent
