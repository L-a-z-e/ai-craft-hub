package com.aicrafthub.payment.adapter.outbound.persistence

import com.aicrafthub.payment.domain.model.PaymentRecord
import com.aicrafthub.payment.domain.model.PaymentRecordId
import com.aicrafthub.payment.domain.model.PgProvider
import com.aicrafthub.payment.domain.model.TransactionId

/**
 * JPA 엔티티를 도메인 모델로 변환한다.
 */
fun PaymentRecordJpaEntity.toDomain(): PaymentRecord =
    PaymentRecord(
        id = PaymentRecordId(id),
        transactionId = TransactionId(transactionId),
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
 */
fun PaymentRecord.toJpaEntity(): PaymentRecordJpaEntity =
    PaymentRecordJpaEntity(
        id = id.value,
        transactionId = transactionId.value,
        paymentKey = paymentKey,
        pgProvider = pgProvider.name,
        method = method,
        rawResponse = rawResponse,
        confirmedAt = confirmedAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
