package com.aicrafthub.payment.application.service.settlement

import com.aicrafthub.payment.application.dto.shared.SettlementResult
import com.aicrafthub.payment.application.port.inbound.settlement.GetSettlementsUseCase
import com.aicrafthub.payment.application.port.inbound.settlement.SettlementPageResult
import com.aicrafthub.payment.application.port.outbound.settlement.SettlementRepository
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * 정산 내역 조회 서비스.
 */
@Service
@Transactional(readOnly = true)
class GetSettlementsService(
    private val settlementRepository: SettlementRepository,
) : GetSettlementsUseCase {
    override fun getBySellerId(
        sellerId: UUID,
        page: Int,
        size: Int,
    ): SettlementPageResult {
        val pagedResult = settlementRepository.findBySellerId(sellerId, page, size)
        return SettlementPageResult(
            items = pagedResult.items.map { SettlementResult.from(it) },
            totalElements = pagedResult.totalElements,
            totalPages = pagedResult.totalPages,
        )
    }
}
