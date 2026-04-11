package com.aicrafthub.payment.application.port.outbound.payment

import com.aicrafthub.payment.domain.model.shared.OrderId
import com.aicrafthub.payment.domain.model.payment.Transaction
import com.aicrafthub.payment.domain.model.payment.TransactionId

/**
 * 결제 주문(orders 테이블) 저장소. Adapter(JPA 등)가 구현한다.
 */
interface OrderRepository {
    fun save(transaction: Transaction): Transaction

    fun findById(id: TransactionId): Transaction?

    fun findByOrderId(orderId: OrderId): Transaction?
}
