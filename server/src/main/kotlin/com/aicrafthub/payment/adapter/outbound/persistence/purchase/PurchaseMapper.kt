package com.aicrafthub.payment.adapter.outbound.persistence.purchase

import com.aicrafthub.payment.domain.model.purchase.Purchase
import com.aicrafthub.payment.domain.model.purchase.PurchaseId
import com.aicrafthub.payment.domain.model.payment.TransactionId
import org.springframework.stereotype.Component
import java.util.UUID

/**
 * 구매 내역 JPA 엔티티 ↔ 도메인 모델 변환.
 */
@Component
class PurchaseMapper {
    /**
     * JPA 엔티티를 도메인 모델로 변환한다.
     * buyerPublicId: users.id(Long) → users.public_id(UUID), Adapter에서 전달
     * skillPublicId: skills.id(Long) → skills.public_id(UUID), Adapter에서 전달
     * orderPublicId: orders.id(Long) → orders.public_id(UUID), Adapter에서 전달
     */
    fun PurchaseJpaEntity.toDomain(
        buyerPublicId: UUID,
        skillPublicId: UUID,
        orderPublicId: UUID,
    ): Purchase =
        Purchase(
            id = PurchaseId(publicId),
            internalId = id,
            buyerId = buyerPublicId,
            skillId = skillPublicId,
            orderId = TransactionId(orderPublicId),
            status = status,
            purchasedAt = purchasedAt,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )

    /**
     * 도메인 모델을 JPA 엔티티로 변환한다.
     * buyerInternalId: users.public_id(UUID) → users.id(Long), Adapter에서 전달
     * skillInternalId: skills.public_id(UUID) → skills.id(Long), Adapter에서 전달
     * orderInternalId: orders.public_id(UUID) → orders.id(Long), Adapter에서 전달
     */
    fun Purchase.toJpaEntity(
        buyerInternalId: Long,
        skillInternalId: Long,
        orderInternalId: Long,
    ): PurchaseJpaEntity =
        PurchaseJpaEntity(
            id = internalId,
            publicId = id.value,
            buyerId = buyerInternalId,
            skillId = skillInternalId,
            orderId = orderInternalId,
            status = status,
            purchasedAt = purchasedAt,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )
}
