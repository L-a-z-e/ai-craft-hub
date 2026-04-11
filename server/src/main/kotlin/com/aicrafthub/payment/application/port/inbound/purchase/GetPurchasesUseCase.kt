package com.aicrafthub.payment.application.port.inbound.purchase

import com.aicrafthub.payment.application.dto.shared.PurchaseResult
import java.util.UUID

/**
 * 구매 내역을 조회한다.
 */
interface GetPurchasesUseCase {
    /**
     * 구매자의 구매 내역을 페이지 단위로 조회한다.
     */
    fun getByBuyerId(
        buyerId: UUID,
        page: Int,
        size: Int,
    ): PurchasePageResult

    /**
     * 구매자가 해당 스킬에 접근 권한이 있는지 확인한다.
     */
    fun hasAccess(
        buyerId: UUID,
        skillId: UUID,
    ): Boolean
}

/**
 * 구매 내역 페이지 결과.
 */
data class PurchasePageResult(
    val items: List<PurchaseResult>,
    val totalElements: Long,
    val totalPages: Int,
)
