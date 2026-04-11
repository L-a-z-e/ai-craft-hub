package com.aicrafthub.payment.domain.model.purchase

import com.aicrafthub.common.domain.model.BaseEntity
import com.aicrafthub.payment.domain.model.payment.TransactionId
import java.time.Instant
import java.util.UUID

/**
 * 구매 내역.
 * 결제 승인 완료 후 생성되며, 사용자의 스킬 접근 권한을 나타낸다.
 */
class Purchase(
    id: PurchaseId,
    val internalId: Long = 0L,
    val buyerId: UUID,
    val skillId: UUID,
    val orderId: TransactionId,
    val status: String = "ACTIVE",
    val purchasedAt: Instant = Instant.now(),
    createdAt: Instant = Instant.now(),
    updatedAt: Instant = Instant.now(),
) : BaseEntity<PurchaseId>(id, createdAt, updatedAt) {
    companion object {
        /**
         * 새 구매 내역을 생성한다.
         */
        fun create(
            buyerId: UUID,
            skillId: UUID,
            orderId: TransactionId,
        ): Purchase =
            Purchase(
                id = PurchaseId.generate(),
                buyerId = buyerId,
                skillId = skillId,
                orderId = orderId,
            )
    }
}
