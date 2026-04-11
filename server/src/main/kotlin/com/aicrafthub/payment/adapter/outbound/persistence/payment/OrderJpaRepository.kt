package com.aicrafthub.payment.adapter.outbound.persistence.payment

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

/**
 * 결제 주문(orders 테이블) JPA 리포지토리.
 */
interface OrderJpaRepository : JpaRepository<OrderJpaEntity, Long> {
    fun findByPublicId(publicId: UUID): OrderJpaEntity?

    fun findByPgOrderId(pgOrderId: String): OrderJpaEntity?
}
