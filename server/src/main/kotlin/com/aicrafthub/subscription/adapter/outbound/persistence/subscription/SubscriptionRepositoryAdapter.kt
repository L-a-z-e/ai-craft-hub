package com.aicrafthub.subscription.adapter.outbound.persistence.subscription

import com.aicrafthub.subscription.application.port.outbound.subscription.SubscriptionRepository
import com.aicrafthub.subscription.domain.model.subscription.Subscription
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionId
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionStatus
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.time.Instant
import java.util.UUID

@Repository
class SubscriptionRepositoryAdapter(
    private val jpaRepository: SubscriptionJpaRepository,
    private val jdbcTemplate: JdbcTemplate,
    private val subscriptionMapper: SubscriptionMapper,
) : SubscriptionRepository {
    override fun save(subscription: Subscription): Subscription {
        val userInternalId = resolveUserInternalId(subscription.userId) ?: 0L
        val saved = jpaRepository.save(with(subscriptionMapper) { subscription.toJpaEntity(userInternalId) })
        val userPublicId = resolveUserPublicId(saved.userId) ?: subscription.userId
        return with(subscriptionMapper) { saved.toDomain(userPublicId) }
    }

    override fun findById(id: SubscriptionId): Subscription? {
        val entity = jpaRepository.findByPublicId(id.value) ?: return null
        val userPublicId = resolveUserPublicId(entity.userId) ?: return null
        return with(subscriptionMapper) { entity.toDomain(userPublicId) }
    }

    override fun findByUserId(userId: UUID): Subscription? {
        val internalUserId = resolveUserInternalId(userId) ?: return null
        val entity = jpaRepository.findByUserId(internalUserId) ?: return null
        return with(subscriptionMapper) { entity.toDomain(userId) }
    }

    override fun findActiveByUserId(userId: UUID): Subscription? {
        val internalUserId = resolveUserInternalId(userId) ?: return null
        val entity = jpaRepository.findByUserIdAndStatus(internalUserId, SubscriptionStatus.ACTIVE.name) ?: return null
        return with(subscriptionMapper) { entity.toDomain(userId) }
    }

    override fun findDueForRenewal(before: Instant): List<Subscription> =
        jpaRepository.findDueForRenewal(before).mapNotNull { entity ->
            val userPublicId = resolveUserPublicId(entity.userId) ?: return@mapNotNull null
            with(subscriptionMapper) { entity.toDomain(userPublicId) }
        }

    override fun findExpiredCancelled(before: Instant): List<Subscription> =
        jpaRepository.findExpiredCancelled(before).mapNotNull { entity ->
            val userPublicId = resolveUserPublicId(entity.userId) ?: return@mapNotNull null
            with(subscriptionMapper) { entity.toDomain(userPublicId) }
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
}
