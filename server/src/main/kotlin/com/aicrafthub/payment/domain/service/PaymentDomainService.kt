package com.aicrafthub.payment.domain.service

import com.aicrafthub.payment.domain.model.payment.Transaction
import com.aicrafthub.payment.domain.model.purchase.Purchase
import com.aicrafthub.payment.domain.model.settlement.SettlementRecord
import com.aicrafthub.payment.domain.model.shared.Money
import com.aicrafthub.payment.domain.model.shared.TransactionId
import java.util.UUID

/**
 * 결제 도메인 서비스.
 * 프레임워크 의존 없는 순수 Kotlin 클래스로,
 * 여러 도메인 객체에 걸친 비즈니스 로직을 처리한다.
 */
class PaymentDomainService {
    /**
     * 새 결제 트랜잭션을 생성한다.
     */
    fun createTransaction(
        buyerId: UUID,
        skillId: UUID,
        amount: Money,
    ): Transaction = Transaction.create(buyerId, skillId, amount)

    /**
     * 결제 승인 금액이 트랜잭션 금액과 일치하는지 검증한다.
     */
    fun validateConfirmation(
        transaction: Transaction,
        amount: Money,
    ): Boolean = transaction.canConfirm() && transaction.amount == amount

    /**
     * 구매 내역을 생성한다.
     * application.service 에서 purchase sub-concept 직접 참조를 제거하기 위해 경유한다.
     */
    fun createPurchase(
        buyerId: UUID,
        skillId: UUID,
        orderId: TransactionId,
    ): Purchase = Purchase.create(buyerId, skillId, orderId)

    /**
     * 판매자의 정산 기록을 생성한다.
     * 플랫폼 수수료(15%)가 자동 차감된다.
     */
    fun createSettlement(
        sellerId: UUID,
        orderId: TransactionId,
        sellAmount: Money,
    ): SettlementRecord = SettlementRecord.create(sellerId, orderId, sellAmount)
}
