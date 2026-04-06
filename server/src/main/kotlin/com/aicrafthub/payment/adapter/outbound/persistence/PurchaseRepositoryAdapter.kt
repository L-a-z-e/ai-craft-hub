package com.aicrafthub.payment.adapter.outbound.persistence

import com.aicrafthub.payment.application.port.outbound.PurchasePagedResult
import com.aicrafthub.payment.application.port.outbound.PurchaseRepository
import com.aicrafthub.payment.domain.model.Purchase
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Repository
import java.util.UUID

/**
 * 구매 내역 저장소 Adapter. PurchaseRepository 포트를 구현한다.
 */
@Repository
class PurchaseRepositoryAdapter(
    private val jpaRepository: PurchaseJpaRepository,
) : PurchaseRepository {
    override fun save(purchase: Purchase): Purchase {
        val entity = purchase.toJpaEntity()
        val saved = jpaRepository.save(entity)
        return saved.toDomain()
    }

    override fun deleteByBuyerIdAndSkillId(
        buyerId: UUID,
        skillId: UUID,
    ) {
        jpaRepository.deleteByBuyerIdAndSkillId(buyerId, skillId)
    }

    override fun existsByBuyerIdAndSkillId(
        buyerId: UUID,
        skillId: UUID,
    ): Boolean = jpaRepository.existsByBuyerIdAndSkillId(buyerId, skillId)

    override fun findByBuyerId(
        buyerId: UUID,
        page: Int,
        size: Int,
    ): PurchasePagedResult {
        val pageable = PageRequest.of(page, size)
        val pageResult = jpaRepository.findByBuyerIdOrderByPurchasedAtDesc(buyerId, pageable)
        val items = pageResult.content.map { it.toDomain() }
        return PurchasePagedResult(
            items = items,
            totalElements = pageResult.totalElements,
            totalPages = pageResult.totalPages,
        )
    }
}
