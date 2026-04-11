package com.aicrafthub.payment.application.port.outbound.purchase

import com.aicrafthub.payment.domain.model.purchase.Purchase
import java.util.UUID

/**
 * 구매 내역 저장소. Adapter(JPA 등)가 구현한다.
 */
interface PurchaseRepository {
    fun save(purchase: Purchase): Purchase

    fun existsByBuyerIdAndSkillId(
        buyerId: UUID,
        skillId: UUID,
    ): Boolean

    fun deleteByBuyerIdAndSkillId(
        buyerId: UUID,
        skillId: UUID,
    )

    fun findByBuyerId(
        buyerId: UUID,
        page: Int,
        size: Int,
    ): PurchasePagedResult
}

/**
 * 구매 내역 페이지네이션 결과. Spring Data 의존을 피한다.
 */
data class PurchasePagedResult(
    val items: List<Purchase>,
    val totalElements: Long,
    val totalPages: Int,
)
