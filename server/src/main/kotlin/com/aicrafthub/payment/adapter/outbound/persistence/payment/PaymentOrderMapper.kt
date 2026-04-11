package com.aicrafthub.payment.adapter.outbound.persistence.payment

import com.aicrafthub.payment.domain.model.payment.PaymentRecord
import com.aicrafthub.payment.domain.model.payment.PaymentRecordId
import com.aicrafthub.payment.domain.model.shared.PgProvider
import com.aicrafthub.payment.domain.model.payment.TransactionId
import org.springframework.stereotype.Component
import java.util.UUID

/**
 * PG사 결제 기록 JPA 엔티티 ↔ 도메인 모델 변환.
 */
@Component
class PaymentOrderMapper {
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
}
