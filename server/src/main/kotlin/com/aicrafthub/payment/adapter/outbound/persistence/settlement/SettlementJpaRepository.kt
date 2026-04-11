package com.aicrafthub.payment.adapter.outbound.persistence.settlement

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository

/**
 * 정산 기록 JPA 리포지토리.
 */
interface SettlementJpaRepository : JpaRepository<SettlementJpaEntity, Long> {
    fun findBySellerIdOrderByCreatedAtDesc(
        sellerId: Long,
        pageable: Pageable,
    ): Page<SettlementJpaEntity>
}
