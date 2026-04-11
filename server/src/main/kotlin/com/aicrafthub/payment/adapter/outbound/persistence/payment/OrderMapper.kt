package com.aicrafthub.payment.adapter.outbound.persistence.payment

import com.aicrafthub.payment.domain.model.shared.Money
import com.aicrafthub.payment.domain.model.shared.OrderId
import com.aicrafthub.payment.domain.model.payment.PaymentStatus
import com.aicrafthub.payment.domain.model.payment.Transaction
import com.aicrafthub.payment.domain.model.payment.TransactionId
import org.springframework.stereotype.Component
import java.util.UUID

/**
 * 결제 주문 JPA 엔티티 ↔ 도메인 모델 변환.
 */
@Component
class OrderMapper {
    /**
     * JPA 엔티티를 도메인 모델로 변환한다.
     * buyerPublicId: users.id(Long) → users.public_id(UUID), Adapter에서 전달
     * skillPublicId: skills.id(Long) → skills.public_id(UUID), Adapter에서 전달
     */
    fun OrderJpaEntity.toDomain(
        buyerPublicId: UUID,
        skillPublicId: UUID,
    ): Transaction =
        Transaction(
            id = TransactionId(publicId),
            internalId = id,
            buyerId = buyerPublicId,
            skillId = skillPublicId,
            orderId = OrderId(pgOrderId),
            amount = Money(amount),
            status =
                runCatching {
                    PaymentStatus.valueOf(status)
                }.getOrElse { throw IllegalStateException("잘못된 결제 상태: $status") },
            createdAt = createdAt,
            updatedAt = updatedAt,
        )

    /**
     * 도메인 모델을 JPA 엔티티로 변환한다.
     * buyerInternalId: users.public_id(UUID) → users.id(Long), Adapter에서 전달
     * skillInternalId: skills.public_id(UUID) → skills.id(Long), Adapter에서 전달
     */
    fun Transaction.toJpaEntity(
        buyerInternalId: Long,
        skillInternalId: Long,
    ): OrderJpaEntity =
        OrderJpaEntity(
            id = internalId,
            publicId = id.value,
            buyerId = buyerInternalId,
            skillId = skillInternalId,
            pgOrderId = orderId.value,
            amount = amount.value,
            status = status.name,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )
}
