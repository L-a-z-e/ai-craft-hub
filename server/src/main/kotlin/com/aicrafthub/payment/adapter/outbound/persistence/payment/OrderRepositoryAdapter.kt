package com.aicrafthub.payment.adapter.outbound.persistence.payment

import com.aicrafthub.payment.application.port.outbound.payment.OrderRepository
import com.aicrafthub.payment.domain.model.shared.OrderId
import com.aicrafthub.payment.domain.model.payment.Transaction
import com.aicrafthub.payment.domain.model.payment.TransactionId
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

/**
 * 결제 주문 저장소 Adapter. OrderRepository 포트를 구현한다.
 */
@Repository
class OrderRepositoryAdapter(
    private val jpaRepository: OrderJpaRepository,
    private val jdbcTemplate: JdbcTemplate,
    private val orderMapper: OrderMapper,
) : OrderRepository {
    override fun save(transaction: Transaction): Transaction {
        val buyerInternalId = resolveUserInternalId(transaction.buyerId) ?: 0L
        val skillInternalId = resolveSkillInternalId(transaction.skillId) ?: 0L
        val entity = with(orderMapper) { transaction.toJpaEntity(buyerInternalId, skillInternalId) }
        val saved = jpaRepository.save(entity)
        val buyerPublicId = resolveUserPublicId(saved.buyerId) ?: transaction.buyerId
        val skillPublicId = resolveSkillPublicId(saved.skillId) ?: transaction.skillId
        return with(orderMapper) { saved.toDomain(buyerPublicId, skillPublicId) }
    }

    override fun findById(id: TransactionId): Transaction? {
        val entity = jpaRepository.findByPublicId(id.value) ?: return null
        val buyerPublicId = resolveUserPublicId(entity.buyerId) ?: return null
        val skillPublicId = resolveSkillPublicId(entity.skillId) ?: return null
        return with(orderMapper) { entity.toDomain(buyerPublicId, skillPublicId) }
    }

    override fun findByOrderId(orderId: OrderId): Transaction? {
        val entity = jpaRepository.findByPgOrderId(orderId.value) ?: return null
        val buyerPublicId = resolveUserPublicId(entity.buyerId) ?: return null
        val skillPublicId = resolveSkillPublicId(entity.skillId) ?: return null
        return with(orderMapper) { entity.toDomain(buyerPublicId, skillPublicId) }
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
}
