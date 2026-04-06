package com.aicrafthub.payment.application.port.outbound

import com.aicrafthub.payment.domain.model.OrderId
import com.aicrafthub.payment.domain.model.Transaction
import com.aicrafthub.payment.domain.model.TransactionId

/**
 * 결제 트랜잭션 저장소. Adapter(JPA 등)가 구현한다.
 */
interface TransactionRepository {
    fun save(transaction: Transaction): Transaction

    fun findById(id: TransactionId): Transaction?

    fun findByOrderId(orderId: OrderId): Transaction?
}
