package com.aicrafthub.payment.application.dto.shared

import com.aicrafthub.payment.domain.model.purchase.Purchase
import com.aicrafthub.payment.domain.model.settlement.SettlementRecord
import com.aicrafthub.payment.domain.model.payment.Transaction
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/**
 * 결제 트랜잭션 결과.
 */
data class TransactionResult(
    val id: UUID,
    val buyerId: UUID,
    val skillId: UUID,
    val orderId: String,
    val amount: BigDecimal,
    val status: String,
    val createdAt: Instant,
) {
    companion object {
        /**
         * 도메인 모델에서 결과 DTO를 생성한다.
         */
        fun from(transaction: Transaction): TransactionResult =
            TransactionResult(
                id = transaction.id.value,
                buyerId = transaction.buyerId,
                skillId = transaction.skillId,
                orderId = transaction.orderId.value,
                amount = transaction.amount.value,
                status = transaction.status.name,
                createdAt = transaction.createdAt,
            )
    }
}

/**
 * 구매 내역 결과.
 */
data class PurchaseResult(
    val id: UUID,
    val buyerId: UUID,
    val skillId: UUID,
    val skillTitle: String?,
    val purchasedAt: Instant,
) {
    companion object {
        /**
         * 도메인 모델에서 결과 DTO를 생성한다.
         */
        fun from(
            purchase: Purchase,
            skillTitle: String? = null,
        ): PurchaseResult =
            PurchaseResult(
                id = purchase.id.value,
                buyerId = purchase.buyerId,
                skillId = purchase.skillId,
                skillTitle = skillTitle,
                purchasedAt = purchase.purchasedAt,
            )
    }
}

/**
 * 정산 기록 결과.
 */
data class SettlementResult(
    val id: Long,
    val sellerId: UUID,
    val sellAmount: BigDecimal,
    val feeAmount: BigDecimal,
    val netAmount: BigDecimal,
    val currency: String,
    val status: String,
    val settledAt: Instant?,
    val createdAt: Instant,
) {
    companion object {
        /**
         * 도메인 모델에서 결과 DTO를 생성한다.
         */
        fun from(settlement: SettlementRecord): SettlementResult =
            SettlementResult(
                id = settlement.id.value,
                sellerId = settlement.sellerId,
                sellAmount = settlement.sellAmount.value,
                feeAmount = settlement.feeAmount.value,
                netAmount = settlement.netAmount.value,
                currency = settlement.currency,
                status = settlement.status.name,
                settledAt = settlement.settledAt,
                createdAt = settlement.createdAt,
            )
    }
}
