package com.aicrafthub.payment.adapter.outbound.persistence

import com.aicrafthub.payment.domain.model.Money
import com.aicrafthub.payment.domain.model.SettlementId
import com.aicrafthub.payment.domain.model.SettlementRecord
import com.aicrafthub.payment.domain.model.SettlementStatus
import com.aicrafthub.payment.domain.model.TransactionId

/**
 * JPA 엔티티를 도메인 모델로 변환한다.
 */
fun SettlementJpaEntity.toDomain(): SettlementRecord =
    SettlementRecord(
        id = SettlementId(id),
        sellerId = sellerId,
        transactionId = TransactionId(transactionId),
        grossAmount = Money(grossAmount),
        feeAmount = Money(feeAmount),
        netAmount = Money(netAmount),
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
 */
fun SettlementRecord.toJpaEntity(): SettlementJpaEntity =
    SettlementJpaEntity(
        id = id.value,
        sellerId = sellerId,
        transactionId = transactionId.value,
        grossAmount = grossAmount.value,
        feeAmount = feeAmount.value,
        netAmount = netAmount.value,
        status = status.name,
        settledAt = settledAt,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
