package com.aicrafthub.payment.adapter.outbound.persistence

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

/**
 * 구매 내역 JPA 리포지토리.
 */
interface PurchaseJpaRepository : JpaRepository<PurchaseJpaEntity, UUID> {
    fun existsByBuyerIdAndSkillId(
        buyerId: UUID,
        skillId: UUID,
    ): Boolean

    fun deleteByBuyerIdAndSkillId(
        buyerId: UUID,
        skillId: UUID,
    )

    fun findByBuyerIdOrderByPurchasedAtDesc(
        buyerId: UUID,
        pageable: Pageable,
    ): Page<PurchaseJpaEntity>
}
