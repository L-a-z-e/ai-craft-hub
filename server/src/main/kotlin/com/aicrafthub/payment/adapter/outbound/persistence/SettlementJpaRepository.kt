package com.aicrafthub.payment.adapter.outbound.persistence

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

/**
 * 정산 기록 JPA 리포지토리.
 */
interface SettlementJpaRepository : JpaRepository<SettlementJpaEntity, UUID> {
    fun findBySellerIdOrderByCreatedAtDesc(
        sellerId: UUID,
        pageable: Pageable,
    ): Page<SettlementJpaEntity>
}
