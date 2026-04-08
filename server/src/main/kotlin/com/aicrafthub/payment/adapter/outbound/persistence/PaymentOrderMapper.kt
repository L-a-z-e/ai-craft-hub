package com.aicrafthub.payment.adapter.outbound.persistence

import com.aicrafthub.payment.domain.model.PaymentRecord
import com.aicrafthub.payment.domain.model.PaymentRecordId
import com.aicrafthub.payment.domain.model.PgProvider
import com.aicrafthub.payment.domain.model.TransactionId
import java.util.UUID

/**
 * JPA 엔티티를 도메인 모델로 변환한다.
 * orderPublicId: orders.id(Long) → orders.public_id(UUID), Adapter에서 전달
 */
fun PaymentOrderJpaEntity.toDomain(orderPublicId: UUID): PaymentRecord =
    PaymentRecord(
        id = PaymentRecordId(id),
        orderId = TransactionId(orderPublicId),
        paymentKey = paymentKey,
        pgProvider =
            runCatching {
                PgProvider.valueOf(pgProvider)
            }.getOrElse { throw IllegalStateException("잘못된 PG 제공자: $pgProvider") },
        method = method,
        rawResponse = rawResponse,
        confirmedAt = confirmedAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

/**
 * 도메인 모델을 JPA 엔티티로 변환한다.
 * orderInternalId: orders.public_id(UUID) → orders.id(Long), Adapter에서 전달
 */
fun PaymentRecord.toJpaEntity(orderInternalId: Long): PaymentOrderJpaEntity =
    PaymentOrderJpaEntity(
        id = id.value,
        orderId = orderInternalId,
        paymentKey = paymentKey,
        pgProvider = pgProvider.name,
        method = method,
        rawResponse = rawResponse,
        confirmedAt = confirmedAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
