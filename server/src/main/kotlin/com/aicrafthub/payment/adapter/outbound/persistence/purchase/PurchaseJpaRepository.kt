package com.aicrafthub.payment.adapter.outbound.persistence.purchase

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

/**
 * 구매 내역 JPA 리포지토리.
 */
interface PurchaseJpaRepository : JpaRepository<PurchaseJpaEntity, Long> {
    fun findByPublicId(publicId: UUID): PurchaseJpaEntity?

    fun existsByBuyerIdAndSkillId(
        buyerId: Long,
        skillId: Long,
    ): Boolean

    fun deleteByBuyerIdAndSkillId(
        buyerId: Long,
        skillId: Long,
    )

    fun findByBuyerIdOrderByPurchasedAtDesc(
        buyerId: Long,
        pageable: Pageable,
    ): Page<PurchaseJpaEntity>
}
