package com.aicrafthub.payment.domain.model.settlement

import com.aicrafthub.common.domain.model.BaseEntity
import com.aicrafthub.payment.domain.model.payment.TransactionId
import com.aicrafthub.payment.domain.model.shared.Money
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/**
 * 정산 기록.
 * 결제 승인 후 판매자에게 정산할 금액을 관리한다.
 * 플랫폼 수수료율(15%)을 적용하여 순수익을 계산한다.
 */
class SettlementRecord(
    id: SettlementId,
    val sellerId: UUID,
    val orderId: TransactionId,
    val sellAmount: Money,
    val feeAmount: Money,
    val netAmount: Money,
    val currency: String = "KRW",
    val status: SettlementStatus = SettlementStatus.PENDING,
    val settledAt: Instant? = null,
    createdAt: Instant = Instant.now(),
    updatedAt: Instant = Instant.now(),
) : BaseEntity<SettlementId>(id, createdAt, updatedAt) {
    /**
     * 정산을 처리 중으로 변경한다 (PENDING -> PROCESSING).
     */
    fun startProcessing(): SettlementRecord {
        check(status == SettlementStatus.PENDING) { "정산 처리를 시작할 수 없는 상태입니다: $status" }
        return copy(status = SettlementStatus.PROCESSING)
    }

    /**
     * 정산을 완료한다 (PROCESSING -> COMPLETED).
     */
    fun complete(): SettlementRecord {
        check(status == SettlementStatus.PROCESSING) { "정산을 완료할 수 없는 상태입니다: $status" }
        return copy(status = SettlementStatus.COMPLETED, settledAt = Instant.now())
    }

    /**
     * 정산을 실패 처리한다 (PROCESSING -> FAILED).
     */
    fun fail(): SettlementRecord {
        check(status == SettlementStatus.PROCESSING) { "정산을 실패 처리할 수 없는 상태입니다: $status" }
        return copy(status = SettlementStatus.FAILED)
    }

    private fun copy(
        status: SettlementStatus = this.status,
        settledAt: Instant? = this.settledAt,
    ): SettlementRecord =
        SettlementRecord(
            id = id,
            sellerId = sellerId,
            orderId = orderId,
            sellAmount = sellAmount,
            feeAmount = feeAmount,
            netAmount = netAmount,
            currency = currency,
            status = status,
            settledAt = settledAt,
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )

    companion object {
        /** 플랫폼 수수료율 15% */
        val PLATFORM_FEE_RATE: BigDecimal = BigDecimal("0.15")

        /**
         * 새 정산 기록을 생성한다.
         * 플랫폼 수수료(15%)를 차감하여 순수익을 계산한다.
         */
        fun create(
            sellerId: UUID,
            orderId: TransactionId,
            sellAmount: Money,
            currency: String = "KRW",
        ): SettlementRecord {
            val feeAmount = sellAmount * PLATFORM_FEE_RATE
            val netAmount = sellAmount - feeAmount
            return SettlementRecord(
                id = SettlementId.generate(),
                sellerId = sellerId,
                orderId = orderId,
                sellAmount = sellAmount,
                feeAmount = feeAmount,
                netAmount = netAmount,
                currency = currency,
            )
        }
    }
}
