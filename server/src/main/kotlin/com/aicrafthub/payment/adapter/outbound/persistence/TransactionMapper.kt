package com.aicrafthub.payment.adapter.outbound.persistence

import com.aicrafthub.payment.domain.model.Money
import com.aicrafthub.payment.domain.model.OrderId
import com.aicrafthub.payment.domain.model.PaymentStatus
import com.aicrafthub.payment.domain.model.Transaction
import com.aicrafthub.payment.domain.model.TransactionId

/**
 * JPA 엔티티를 도메인 모델로 변환한다.
 */
fun TransactionJpaEntity.toDomain(): Transaction =
    Transaction(
        id = TransactionId(id),
        buyerId = buyerId,
        skillId = skillId,
        orderId = OrderId(orderId),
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
 */
fun Transaction.toJpaEntity(): TransactionJpaEntity =
    TransactionJpaEntity(
        id = id.value,
        buyerId = buyerId,
        skillId = skillId,
        orderId = orderId.value,
        amount = amount.value,
        status = status.name,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
