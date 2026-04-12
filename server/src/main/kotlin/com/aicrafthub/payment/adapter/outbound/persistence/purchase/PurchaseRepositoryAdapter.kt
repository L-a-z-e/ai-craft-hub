package com.aicrafthub.payment.adapter.outbound.persistence.purchase

import com.aicrafthub.payment.application.port.outbound.purchase.PurchasePagedResult
import com.aicrafthub.payment.application.port.outbound.purchase.PurchaseRepository
import com.aicrafthub.payment.domain.model.purchase.Purchase
import org.springframework.data.domain.PageRequest
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

/**
 * 구매 내역 저장소 Adapter. PurchaseRepository 포트를 구현한다.
 */
@Repository
class PurchaseRepositoryAdapter(
    private val jpaRepository: PurchaseJpaRepository,
    private val jdbcTemplate: JdbcTemplate,
    private val purchaseMapper: PurchaseMapper,
) : PurchaseRepository {
    override fun save(purchase: Purchase): Purchase {
        val buyerInternalId = resolveUserInternalId(purchase.buyerId) ?: 0L
        val skillInternalId = resolveSkillInternalId(purchase.skillId) ?: 0L
        val orderInternalId = resolveOrderInternalId(purchase.orderId.value) ?: 0L
        val entity = with(purchaseMapper) { purchase.toJpaEntity(buyerInternalId, skillInternalId, orderInternalId) }
        val saved = jpaRepository.save(entity)
        val buyerPublicId = resolveUserPublicId(saved.buyerId) ?: purchase.buyerId
        val skillPublicId = resolveSkillPublicId(saved.skillId) ?: purchase.skillId
        val orderPublicId = resolveOrderPublicId(saved.orderId) ?: purchase.orderId.value
        return with(purchaseMapper) { saved.toDomain(buyerPublicId, skillPublicId, orderPublicId) }
    }

    override fun deleteByBuyerIdAndSkillId(
        buyerId: UUID,
        skillId: UUID,
    ) {
        val internalBuyerId = resolveUserInternalId(buyerId) ?: return
        val internalSkillId = resolveSkillInternalId(skillId) ?: return
        jpaRepository.deleteByBuyerIdAndSkillId(internalBuyerId, internalSkillId)
    }

    override fun existsByBuyerIdAndSkillId(
        buyerId: UUID,
        skillId: UUID,
    ): Boolean {
        val internalBuyerId = resolveUserInternalId(buyerId) ?: return false
        val internalSkillId = resolveSkillInternalId(skillId) ?: return false
        return jpaRepository.existsByBuyerIdAndSkillId(internalBuyerId, internalSkillId)
    }

    override fun findByBuyerId(
        buyerId: UUID,
        page: Int,
        size: Int,
    ): PurchasePagedResult {
        val internalBuyerId =
            resolveUserInternalId(buyerId)
                ?: return PurchasePagedResult(emptyList(), 0L, 0)
        val pageable = PageRequest.of(page, size)
        val pageResult = jpaRepository.findByBuyerIdOrderByPurchasedAtDesc(internalBuyerId, pageable)
        // N+1 방지: 루프 외부에서 IN 쿼리로 일괄 조회
        val buyerIds = pageResult.content.map { it.buyerId }.toSet()
        val skillIds = pageResult.content.map { it.skillId }.toSet()
        val orderIds = pageResult.content.map { it.orderId }.toSet()
        val buyerPublicIds = resolveUsersPublicIds(buyerIds)
        val skillPublicIds = resolveSkillsPublicIds(skillIds)
        val orderPublicIds = resolveOrdersPublicIds(orderIds)
        val items =
            pageResult.content.mapNotNull { entity ->
                val buyerPublicId = buyerPublicIds[entity.buyerId] ?: return@mapNotNull null
                val skillPublicId = skillPublicIds[entity.skillId] ?: return@mapNotNull null
                val orderPublicId = orderPublicIds[entity.orderId] ?: return@mapNotNull null
                with(purchaseMapper) { entity.toDomain(buyerPublicId, skillPublicId, orderPublicId) }
            }
        return PurchasePagedResult(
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

    /** skills.public_id(UUID) → skills.id(Long) 조회 */
    private fun resolveSkillInternalId(skillId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM skills WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                skillId,
            ).firstOrNull()

    /** skills.id(Long) → skills.public_id(UUID) 조회 */
    private fun resolveSkillPublicId(internalId: Long): UUID? =
        jdbcTemplate
            .query(
                "SELECT public_id FROM skills WHERE id = ?",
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

    /** skills 내부 id 여러 건 → public_id 일괄 조회. N+1 방지용 IN 쿼리 */
    private fun resolveSkillsPublicIds(internalIds: Set<Long>): Map<Long, UUID> {
        if (internalIds.isEmpty()) return emptyMap()
        val placeholders = internalIds.joinToString(", ") { "?" }
        val sql = "SELECT id, public_id FROM skills WHERE id IN ($placeholders)"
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
