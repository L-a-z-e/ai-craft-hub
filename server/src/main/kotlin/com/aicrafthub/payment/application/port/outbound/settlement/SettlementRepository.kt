package com.aicrafthub.payment.application.port.outbound.settlement

import com.aicrafthub.payment.domain.model.settlement.SettlementRecord
import java.util.UUID

/**
 * 정산 기록 저장소. Adapter(JPA 등)가 구현한다.
 */
interface SettlementRepository {
    fun save(settlement: SettlementRecord): SettlementRecord

    fun findBySellerId(
        sellerId: UUID,
        page: Int,
        size: Int,
    ): SettlementPagedResult
}

/**
 * 정산 기록 페이지네이션 결과. Spring Data 의존을 피한다.
 */
data class SettlementPagedResult(
    val items: List<SettlementRecord>,
    val totalElements: Long,
    val totalPages: Int,
)
