package com.aicrafthub.payment.domain.model.payment

import com.aicrafthub.common.domain.model.BaseEntity
import com.aicrafthub.payment.domain.model.shared.Money
import com.aicrafthub.payment.domain.model.shared.OrderId
import com.aicrafthub.payment.domain.model.shared.TransactionId
import java.time.Instant
import java.util.UUID

/**
 * 결제 트랜잭션 애그리거트 루트.
 * 불변 객체로 상태 변경 시 새 인스턴스를 반환한다.
 */
class Transaction(
    id: TransactionId,
    val internalId: Long = 0L,
    val buyerId: UUID,
    val skillId: UUID,
    val orderId: OrderId,
    val amount: Money,
    val status: PaymentStatus = PaymentStatus.PENDING,
    createdAt: Instant = Instant.now(),
    updatedAt: Instant = Instant.now(),
) : BaseEntity<TransactionId>(id, createdAt, updatedAt) {
    /**
     * 결제를 승인한다 (PENDING -> CONFIRMED).
     */
    fun confirm(): Transaction {
        check(canConfirm()) { "결제를 승인할 수 없는 상태입니다: $status" }
        return copy(status = PaymentStatus.CONFIRMED)
    }

    /**
     * 결제를 실패 처리한다 (PENDING -> FAILED).
     */
    fun fail(): Transaction {
        check(status == PaymentStatus.PENDING) { "결제를 실패 처리할 수 없는 상태입니다: $status" }
        return copy(status = PaymentStatus.FAILED)
    }

    /**
     * 결제를 취소한다 (PENDING -> CANCELLED).
     */
    fun cancel(): Transaction {
        check(status == PaymentStatus.PENDING) { "결제를 취소할 수 없는 상태입니다: $status" }
        return copy(status = PaymentStatus.CANCELLED)
    }

    /**
     * 결제를 환불한다 (CONFIRMED -> REFUNDED).
     */
    fun refund(): Transaction {
        check(canRefund()) { "환불할 수 없는 상태입니다: $status" }
        return copy(status = PaymentStatus.REFUNDED)
    }

    /**
     * 결제 승인이 가능한 상태인지 확인한다.
     */
    fun canConfirm(): Boolean = status == PaymentStatus.PENDING

    /**
     * 환불이 가능한 상태인지 확인한다.
     */
    fun canRefund(): Boolean = status == PaymentStatus.CONFIRMED

    private fun copy(status: PaymentStatus = this.status): Transaction =
        Transaction(
            id = id,
            internalId = internalId,
            buyerId = buyerId,
            skillId = skillId,
            orderId = orderId,
            amount = amount,
            status = status,
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )

    companion object {
        /**
         * 새 결제 트랜잭션을 생성한다.
         */
        fun create(
            buyerId: UUID,
            skillId: UUID,
            amount: Money,
        ): Transaction =
            Transaction(
                id = TransactionId.generate(),
                buyerId = buyerId,
                skillId = skillId,
                orderId = OrderId.generate(),
                amount = amount,
            )
    }
}
