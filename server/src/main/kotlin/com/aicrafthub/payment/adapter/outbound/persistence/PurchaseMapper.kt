package com.aicrafthub.payment.adapter.outbound.persistence

import com.aicrafthub.payment.domain.model.Purchase
import com.aicrafthub.payment.domain.model.PurchaseId
import com.aicrafthub.payment.domain.model.TransactionId

/**
 * JPA 엔티티를 도메인 모델로 변환한다.
 */
fun PurchaseJpaEntity.toDomain(): Purchase =
    Purchase(
        id = PurchaseId(id),
        buyerId = buyerId,
        skillId = skillId,
        transactionId = TransactionId(transactionId),
        purchasedAt = purchasedAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

/**
 * 도메인 모델을 JPA 엔티티로 변환한다.
 */
fun Purchase.toJpaEntity(): PurchaseJpaEntity =
    PurchaseJpaEntity(
        id = id.value,
        buyerId = buyerId,
        skillId = skillId,
        transactionId = transactionId.value,
        purchasedAt = purchasedAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
