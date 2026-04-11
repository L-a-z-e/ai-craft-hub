package com.aicrafthub.payment.application.port.inbound.settlement

import com.aicrafthub.payment.application.dto.shared.SettlementResult
import java.util.UUID

/**
 * 정산 내역을 조회한다.
 */
interface GetSettlementsUseCase {
    /**
     * 판매자의 정산 내역을 페이지 단위로 조회한다.
     */
    fun getBySellerId(
        sellerId: UUID,
        page: Int,
        size: Int,
    ): SettlementPageResult
}

/**
 * 정산 내역 페이지 결과.
 */
data class SettlementPageResult(
    val items: List<SettlementResult>,
    val totalElements: Long,
    val totalPages: Int,
)
