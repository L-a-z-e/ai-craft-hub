package com.aicrafthub.payment.adapter.outbound.persistence

import com.aicrafthub.payment.application.port.outbound.SettlementPagedResult
import com.aicrafthub.payment.application.port.outbound.SettlementRepository
import com.aicrafthub.payment.domain.model.SettlementRecord
import org.springframework.data.domain.PageRequest
import org.springframework.stereotype.Repository
import java.util.UUID

/**
 * 정산 기록 저장소 Adapter. SettlementRepository 포트를 구현한다.
 */
@Repository
class SettlementRepositoryAdapter(
    private val jpaRepository: SettlementJpaRepository,
) : SettlementRepository {
    override fun save(settlement: SettlementRecord): SettlementRecord {
        val entity = settlement.toJpaEntity()
        val saved = jpaRepository.save(entity)
        return saved.toDomain()
    }

    override fun findBySellerId(
        sellerId: UUID,
        page: Int,
        size: Int,
    ): SettlementPagedResult {
        val pageable = PageRequest.of(page, size)
        val pageResult = jpaRepository.findBySellerIdOrderByCreatedAtDesc(sellerId, pageable)
        val items = pageResult.content.map { it.toDomain() }
        return SettlementPagedResult(
            items = items,
            totalElements = pageResult.totalElements,
            totalPages = pageResult.totalPages,
        )
    }
}
