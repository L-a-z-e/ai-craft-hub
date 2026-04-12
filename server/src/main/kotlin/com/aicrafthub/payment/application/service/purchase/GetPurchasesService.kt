package com.aicrafthub.payment.application.service.purchase

import com.aicrafthub.payment.application.dto.shared.PurchaseResult
import com.aicrafthub.payment.application.port.inbound.purchase.GetPurchasesUseCase
import com.aicrafthub.payment.application.port.inbound.purchase.PurchasePageResult
import com.aicrafthub.payment.application.port.outbound.SkillInfoPort
import com.aicrafthub.payment.application.port.outbound.purchase.PurchaseRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * 구매 내역 조회 서비스.
 */
@Service
@Transactional(readOnly = true)
class GetPurchasesService(
    private val purchaseRepository: PurchaseRepository,
    private val skillInfoPort: SkillInfoPort,
) : GetPurchasesUseCase {
    override fun getByBuyerId(
        buyerId: UUID,
        page: Int,
        size: Int,
    ): PurchasePageResult {
        val pagedResult = purchaseRepository.findByBuyerId(buyerId, page, size)
        // N+1 방지: skillId를 모아 IN 쿼리로 일괄 조회
        val skillIds = pagedResult.items.map { it.skillId }.toSet()
        val titles = skillInfoPort.getSkillTitles(skillIds)
        return PurchasePageResult(
            items =
                pagedResult.items.map {
                    PurchaseResult.from(it, titles[it.skillId])
                },
            totalElements = pagedResult.totalElements,
            totalPages = pagedResult.totalPages,
        )
    }

    override fun hasAccess(
        buyerId: UUID,
        skillId: UUID,
    ): Boolean = purchaseRepository.existsByBuyerIdAndSkillId(buyerId, skillId)
}
