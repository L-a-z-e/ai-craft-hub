package com.aicrafthub.payment.adapter.outbound.persistence.payment

import org.springframework.data.jpa.repository.JpaRepository

/**
 * PG사 결제 주문 기록(payment_orders 테이블) JPA 리포지토리.
 */
interface PaymentOrderJpaRepository : JpaRepository<PaymentOrderJpaEntity, Long> {
    fun findByOrderId(orderId: Long): PaymentOrderJpaEntity?
}
