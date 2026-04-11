package com.aicrafthub.payment.adapter.outbound.persistence.settlement

import com.aicrafthub.payment.domain.model.shared.Money
import com.aicrafthub.payment.domain.model.settlement.SettlementId
import com.aicrafthub.payment.domain.model.settlement.SettlementRecord
import com.aicrafthub.payment.domain.model.settlement.SettlementStatus
import com.aicrafthub.payment.domain.model.payment.TransactionId
import org.springframework.stereotype.Component
import java.util.UUID

/**
 * 정산 기록 JPA 엔티티 ↔ 도메인 모델 변환.
 */
@Component
class SettlementMapper {
    /**
     * JPA 엔티티를 도메인 모델로 변환한다.
     * sellerPublicId: users.id(Long) → users.public_id(UUID), Adapter에서 전달
     * orderPublicId: orders.id(Long) → orders.public_id(UUID), Adapter에서 전달
     */
    fun SettlementJpaEntity.toDomain(
        sellerPublicId: UUID,
        orderPublicId: UUID,
    ): SettlementRecord =
        SettlementRecord(
            id = SettlementId(id),
            sellerId = sellerPublicId,
            orderId = TransactionId(orderPublicId),
            sellAmount = Money(sellAmount),
            feeAmount = Money(feeAmount),
            netAmount = Money(netAmount),
            currency = currency,
            status =
                runCatching {
                    SettlementStatus.valueOf(status)
                }.getOrElse { throw IllegalStateException("잘못된 정산 상태: $status") },
            settledAt = settledAt,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )

    /**
     * 도메인 모델을 JPA 엔티티로 변환한다.
     * sellerInternalId: users.public_id(UUID) → users.id(Long), Adapter에서 전달
     * orderInternalId: orders.public_id(UUID) → orders.id(Long), Adapter에서 전달
     */
    fun SettlementRecord.toJpaEntity(
        sellerInternalId: Long,
        orderInternalId: Long,
    ): SettlementJpaEntity =
        SettlementJpaEntity(
            id = id.value,
            sellerId = sellerInternalId,
            orderId = orderInternalId,
            sellAmount = sellAmount.value,
            feeAmount = feeAmount.value,
            netAmount = netAmount.value,
            currency = currency,
            status = status.name,
            settledAt = settledAt,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )
}
