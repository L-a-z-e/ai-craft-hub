package com.aicrafthub.payment.application.port.outbound.payment

import com.aicrafthub.payment.domain.model.payment.PaymentRecord
import com.aicrafthub.payment.domain.model.payment.TransactionId

/**
 * PG사 결제 주문 기록(payment_orders 테이블) 저장소. Adapter(JPA 등)가 구현한다.
 */
interface PaymentOrderRepository {
    fun save(paymentRecord: PaymentRecord): PaymentRecord

    fun findByOrderId(orderId: TransactionId): PaymentRecord?
}
