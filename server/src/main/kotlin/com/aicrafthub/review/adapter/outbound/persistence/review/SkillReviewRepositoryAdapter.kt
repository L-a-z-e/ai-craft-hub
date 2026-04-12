package com.aicrafthub.review.adapter.outbound.persistence.review

import com.aicrafthub.review.application.port.outbound.review.SkillReviewRepository
import com.aicrafthub.review.domain.model.review.ReviewId
import com.aicrafthub.review.domain.model.review.SkillReview
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class SkillReviewRepositoryAdapter(
    private val jpaRepository: SkillReviewJpaRepository,
    private val jdbcTemplate: JdbcTemplate,
    private val skillReviewMapper: SkillReviewMapper,
) : SkillReviewRepository {
    override fun save(review: SkillReview): SkillReview {
        val skillInternalId = resolveSkillInternalId(review.skillId) ?: 0L
        val reviewerInternalId = resolveUserInternalId(review.reviewerId) ?: 0L
        val entity = with(skillReviewMapper) { review.toJpaEntity(skillInternalId, reviewerInternalId) }
        val saved = jpaRepository.save(entity)
        val skillPublicId = resolveSkillPublicId(saved.skillId) ?: review.skillId
        val reviewerPublicId = resolveUserPublicId(saved.reviewerId) ?: review.reviewerId
        return with(skillReviewMapper) { saved.toDomain(skillPublicId, reviewerPublicId) }
    }

    override fun findById(id: ReviewId): SkillReview? {
        val entity = jpaRepository.findByPublicId(id.value) ?: return null
        val skillPublicId = resolveSkillPublicId(entity.skillId) ?: return null
        val reviewerPublicId = resolveUserPublicId(entity.reviewerId) ?: return null
        return with(skillReviewMapper) { entity.toDomain(skillPublicId, reviewerPublicId) }
    }

    override fun findBySkillId(
        skillId: UUID,
        pageable: Pageable,
    ): Page<SkillReview> {
        val internalSkillId = resolveSkillInternalId(skillId) ?: return Page.empty(pageable)
        val entityPage = jpaRepository.findBySkillId(internalSkillId, pageable)
        val reviewerIds = entityPage.content.map { it.reviewerId }.toSet()
        val reviewerPublicIds = resolveUsersPublicIds(reviewerIds)
        val items =
            entityPage.content.mapNotNull { entity ->
                val reviewerPublicId = reviewerPublicIds[entity.reviewerId] ?: return@mapNotNull null
                with(skillReviewMapper) { entity.toDomain(skillId, reviewerPublicId) }
            }
        return PageImpl(items, pageable, entityPage.totalElements)
    }

    override fun findAllBySkillId(skillId: UUID): List<SkillReview> {
        val internalSkillId = resolveSkillInternalId(skillId) ?: return emptyList()
        val entities = jpaRepository.findAllBySkillId(internalSkillId)
        val reviewerIds = entities.map { it.reviewerId }.toSet()
        val reviewerPublicIds = resolveUsersPublicIds(reviewerIds)
        return entities.mapNotNull { entity ->
            val reviewerPublicId = reviewerPublicIds[entity.reviewerId] ?: return@mapNotNull null
            with(skillReviewMapper) { entity.toDomain(skillId, reviewerPublicId) }
        }
    }

    override fun existsBySkillIdAndReviewerId(
        skillId: UUID,
        reviewerId: UUID,
    ): Boolean {
        val internalSkillId = resolveSkillInternalId(skillId) ?: return false
        val internalReviewerId = resolveUserInternalId(reviewerId) ?: return false
        return jpaRepository.existsBySkillIdAndReviewerId(internalSkillId, internalReviewerId)
    }

    override fun delete(review: SkillReview) {
        jpaRepository.deleteById(review.internalId)
    }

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
}
