package com.aicrafthub.payment.adapter.outbound.persistence.settlement

import com.aicrafthub.payment.application.port.outbound.settlement.SettlementPagedResult
import com.aicrafthub.payment.application.port.outbound.settlement.SettlementRepository
import com.aicrafthub.payment.domain.model.settlement.SettlementRecord
import org.springframework.data.domain.PageRequest
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

/**
 * 정산 기록 저장소 Adapter. SettlementRepository 포트를 구현한다.
 */
@Repository
class SettlementRepositoryAdapter(
    private val jpaRepository: SettlementJpaRepository,
    private val jdbcTemplate: JdbcTemplate,
    private val settlementMapper: SettlementMapper,
) : SettlementRepository {
    override fun save(settlement: SettlementRecord): SettlementRecord {
        val sellerInternalId = resolveUserInternalId(settlement.sellerId) ?: 0L
        val orderInternalId = resolveOrderInternalId(settlement.orderId.value) ?: 0L
        val entity = with(settlementMapper) { settlement.toJpaEntity(sellerInternalId, orderInternalId) }
        val saved = jpaRepository.save(entity)
        val sellerPublicId = resolveUserPublicId(saved.sellerId) ?: settlement.sellerId
        val orderPublicId = resolveOrderPublicId(saved.orderId) ?: settlement.orderId.value
        return with(settlementMapper) { saved.toDomain(sellerPublicId, orderPublicId) }
    }

    override fun findBySellerId(
        sellerId: UUID,
        page: Int,
        size: Int,
    ): SettlementPagedResult {
        val internalSellerId =
            resolveUserInternalId(sellerId)
                ?: return SettlementPagedResult(emptyList(), 0L, 0)
        val pageable = PageRequest.of(page, size)
        val pageResult = jpaRepository.findBySellerIdOrderByCreatedAtDesc(internalSellerId, pageable)
        // N+1 방지: 루프 외부에서 IN 쿼리로 일괄 조회
        val sellerIds = pageResult.content.map { it.sellerId }.toSet()
        val orderIds = pageResult.content.map { it.orderId }.toSet()
        val sellerPublicIds = resolveUsersPublicIds(sellerIds)
        val orderPublicIds = resolveOrdersPublicIds(orderIds)
        val items =
            pageResult.content.mapNotNull { entity ->
                val sellerPublicId = sellerPublicIds[entity.sellerId] ?: return@mapNotNull null
                val orderPublicId = orderPublicIds[entity.orderId] ?: return@mapNotNull null
                with(settlementMapper) { entity.toDomain(sellerPublicId, orderPublicId) }
            }
        return SettlementPagedResult(
            items = items,
            totalElements = pageResult.totalElements,
            totalPages = pageResult.totalPages,
        )
    }

    /** users.public_id(UUID) → users.id(Long) 조회 */
    private fun resolveUserInternalId(userId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM users WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                userId,
            ).firstOrNull()

    /** users.id(Long) → users.public_id(UUID) 조회 */
    private fun resolveUserPublicId(internalId: Long): UUID? =
        jdbcTemplate
            .query(
                "SELECT public_id FROM users WHERE id = ?",
                { rs, _ -> rs.getObject("public_id", UUID::class.java) },
                internalId,
            ).firstOrNull()

    /** orders.public_id(UUID) → orders.id(Long) 조회 */
    private fun resolveOrderInternalId(publicId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM orders WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                publicId,
            ).firstOrNull()

    /** orders.id(Long) → orders.public_id(UUID) 조회 */
    private fun resolveOrderPublicId(internalId: Long): UUID? =
        jdbcTemplate
            .query(
                "SELECT public_id FROM orders WHERE id = ?",
                { rs, _ -> rs.getObject("public_id", UUID::class.java) },
                internalId,
            ).firstOrNull()

    /** users 내부 id 여러 건 → public_id 일괄 조회. N+1 방지용 IN 쿼리 */
    private fun resolveUsersPublicIds(internalIds: Set<Long>): Map<Long, UUID> {
        if (internalIds.isEmpty()) return emptyMap()
        val placeholders = internalIds.joinToString(", ") { "?" }
        val sql = "SELECT id, public_id FROM users WHERE id IN ($placeholders)"
        val result = mutableMapOf<Long, UUID>()
        jdbcTemplate.query(sql, { rs, _ ->
            result[rs.getLong("id")] = rs.getObject("public_id", UUID::class.java)
        }, *internalIds.toTypedArray())
        return result
    }

    /** orders 내부 id 여러 건 → public_id 일괄 조회. N+1 방지용 IN 쿼리 */
    private fun resolveOrdersPublicIds(internalIds: Set<Long>): Map<Long, UUID> {
        if (internalIds.isEmpty()) return emptyMap()
        val placeholders = internalIds.joinToString(", ") { "?" }
        val sql = "SELECT id, public_id FROM orders WHERE id IN ($placeholders)"
        val result = mutableMapOf<Long, UUID>()
        jdbcTemplate.query(sql, { rs, _ ->
            result[rs.getLong("id")] = rs.getObject("public_id", UUID::class.java)
        }, *internalIds.toTypedArray())
        return result
    }
}
