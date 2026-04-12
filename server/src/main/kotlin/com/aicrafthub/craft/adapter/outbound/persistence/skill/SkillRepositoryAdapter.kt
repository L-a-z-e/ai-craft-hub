package com.aicrafthub.craft.adapter.outbound.persistence.skill

import com.aicrafthub.craft.application.port.outbound.skill.PagedResult
import com.aicrafthub.craft.application.port.outbound.skill.SkillRepository
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillStatus
import com.aicrafthub.craft.domain.model.skill.Skill
import jakarta.persistence.EntityManager
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import org.springframework.transaction.annotation.Transactional
import java.math.BigDecimal
import java.util.UUID

/**
 * 스킬 저장소 Adapter. SkillRepository 포트를 구현한다.
 * V39 이후: skill_stats 테이블을 함께 저장/조회한다.
 */
@Repository
class SkillRepositoryAdapter(
    private val jpaRepository: SkillJpaRepository,
    private val statsRepository: SkillStatsJpaRepository,
    private val qualityScoreRepository: SkillQualityScoreJpaRepository,
    private val tagRepository: SkillTagJdbcRepository,
    private val entityManager: EntityManager,
    private val jdbcTemplate: JdbcTemplate,
    private val skillMapper: SkillMapper,
) : SkillRepository {
    @Transactional
    override fun save(skill: Skill): Skill {
        val authorInternalId = resolveUserInternalId(skill.authorId) ?: 0L
        val categoryInternalId = skill.categoryId?.let { resolveCategoryInternalId(it.value) }
        val entity = with(skillMapper) { skill.toJpaEntity(authorInternalId, categoryInternalId) }
        val saved = jpaRepository.save(entity)
        entityManager.flush()
        tagRepository.saveTags(saved.id, skill.tags)
        val tags = tagRepository.findTagsBySkillId(saved.id)
        // skill_stats 신규 생성 여부 판단 — 기존 stats가 없으면 isNew=true
        val existingStats = statsRepository.findById(saved.id).orElse(null)
        val stats =
            statsRepository.save(
                SkillStatsJpaEntity(
                    skillId = saved.id,
                    avgRating = existingStats?.avgRating ?: BigDecimal.ZERO,
                    reviewCount = existingStats?.reviewCount ?: 0,
                    downloadCount = existingStats?.downloadCount ?: 0,
                    viewCount = existingStats?.viewCount ?: 0,
                    isNew = existingStats == null,
                ),
            )
        // skill_quality_scores 저장 (도메인 모델에 qualityScore가 있는 경우)
        val savedQualityScore =
            skill.qualityScore?.let { qs ->
                val existingQs = qualityScoreRepository.findById(saved.id).orElse(null)
                qualityScoreRepository.save(
                    SkillQualityScoreJpaEntity(
                        skillId = saved.id,
                        overallScore = qs.score.toBigDecimal(),
                        completeness = qs.breakdown["completeness"]?.toBigDecimal(),
                        structure = qs.breakdown["structure"]?.toBigDecimal(),
                        clarity = qs.breakdown["clarity"]?.toBigDecimal(),
                        reusability = qs.breakdown["reusability"]?.toBigDecimal(),
                        bestPractices = qs.breakdown["best_practices"]?.toBigDecimal(),
                        reasoning = qs.reasoning.ifBlank { null },
                        isNew = existingQs == null,
                    ),
                )
                qs
            }
        return with(skillMapper) {
            saved.toDomain(
                authorPublicId = skill.authorId,
                categoryPublicId = skill.categoryId?.value,
                tags = tags,
                stats = stats,
                qualityScore = savedQualityScore,
            )
        }
    }

    override fun findById(id: SkillId): Skill? {
        val entity = jpaRepository.findByPublicId(id.value) ?: return null
        val tags = tagRepository.findTagsBySkillId(entity.id)
        val authorPublicId = resolveUserPublicId(entity.authorId) ?: return null
        val categoryPublicId = entity.categoryId?.let { resolveCategoryPublicId(it) }
        val stats = statsRepository.findById(entity.id).orElse(null)
        val qualityScore =
            qualityScoreRepository.findById(entity.id).orElse(null)?.let {
                with(skillMapper) { it.toQualityScore() }
            }
        return with(skillMapper) { entity.toDomain(authorPublicId, categoryPublicId, tags, stats, qualityScore) }
    }

    override fun findByIdAndAuthorId(
        id: SkillId,
        authorId: UUID,
    ): Skill? {
        val authorInternalId = resolveUserInternalId(authorId) ?: return null
        val entity = jpaRepository.findByPublicIdAndAuthorId(id.value, authorInternalId) ?: return null
        val tags = tagRepository.findTagsBySkillId(entity.id)
        val categoryPublicId = entity.categoryId?.let { resolveCategoryPublicId(it) }
        val stats = statsRepository.findById(entity.id).orElse(null)
        val qualityScore =
            qualityScoreRepository.findById(entity.id).orElse(null)?.let {
                with(skillMapper) { it.toQualityScore() }
            }
        return with(skillMapper) { entity.toDomain(authorId, categoryPublicId, tags, stats, qualityScore) }
    }

    override fun findByAuthorId(
        authorId: UUID,
        status: SkillStatus?,
        page: Int,
        size: Int,
    ): PagedResult<Skill> {
        val authorInternalId = resolveUserInternalId(authorId) ?: return PagedResult(emptyList(), 0L, 0)
        val pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        val pageResult =
            if (status != null) {
                jpaRepository.findByAuthorIdAndStatus(authorInternalId, status.name, pageable)
            } else {
                jpaRepository.findByAuthorId(authorInternalId, pageable)
            }
        // N+1 방지: 목록 내 skill_id를 모아 IN 쿼리로 일괄 조회
        val skillIds = pageResult.content.map { it.id }.toSet()
        val statsMap =
            if (skillIds.isEmpty()) {
                emptyMap()
            } else {
                statsRepository.findAllById(skillIds).associateBy { it.skillId }
            }
        val qualityScoreMap =
            if (skillIds.isEmpty()) {
                emptyMap()
            } else {
                qualityScoreRepository.findAllById(skillIds).associateBy { it.skillId }
            }
        val tagsMap = tagRepository.findTagsBySkillIds(skillIds)
        val categoryInternalIds = pageResult.content.mapNotNull { it.categoryId }.toSet()
        val categoryPublicIdMap = resolveCategoryPublicIds(categoryInternalIds)
        val items =
            pageResult.content.map { entity ->
                val tags = tagsMap[entity.id] ?: emptyList()
                val categoryPublicId = entity.categoryId?.let { categoryPublicIdMap[it] }
                val qualityScore = qualityScoreMap[entity.id]?.let { with(skillMapper) { it.toQualityScore() } }
                with(
                    skillMapper,
                ) { entity.toDomain(authorId, categoryPublicId, tags, statsMap[entity.id], qualityScore) }
            }
        return PagedResult(
            items = items,
            totalElements = pageResult.totalElements,
            totalPages = pageResult.totalPages,
        )
    }

    override fun delete(id: SkillId) {
        val entity = jpaRepository.findByPublicId(id.value) ?: return
        tagRepository.deleteBySkillId(entity.id)
        statsRepository.deleteById(entity.id)
        qualityScoreRepository.deleteById(entity.id)
        jpaRepository.deleteById(entity.id)
    }

    /** users.public_id(UUID) → users.id(Long) */
    private fun resolveUserInternalId(userId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM users WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                userId,
            ).firstOrNull()

    /** users.id(Long) → users.public_id(UUID) */
    private fun resolveUserPublicId(userInternalId: Long): UUID? =
        jdbcTemplate
            .query(
                "SELECT public_id FROM users WHERE id = ?",
                { rs, _ -> rs.getObject("public_id", UUID::class.java) },
                userInternalId,
            ).firstOrNull()

    /** categories.public_id(UUID) → categories.id(Long) */
    private fun resolveCategoryInternalId(publicId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM categories WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                publicId,
            ).firstOrNull()

    /** categories.id(Long) → categories.public_id(UUID) */
    private fun resolveCategoryPublicId(internalId: Long): UUID? =
        jdbcTemplate
            .query(
                "SELECT public_id FROM categories WHERE id = ?",
                { rs, _ -> rs.getObject("public_id", UUID::class.java) },
                internalId,
            ).firstOrNull()

    /** categories.id(Long) 여러 개를 categories.public_id(UUID)로 일괄 변환한다. (N+1 방지) */
    private fun resolveCategoryPublicIds(internalIds: Set<Long>): Map<Long, UUID> {
        if (internalIds.isEmpty()) return emptyMap()
        val placeholders = internalIds.joinToString(", ") { "?" }
        val sql = "SELECT id, public_id FROM categories WHERE id IN ($placeholders)"
        val result = mutableMapOf<Long, UUID>()
        jdbcTemplate.query(sql, { rs, _ ->
            result[rs.getLong("id")] = rs.getObject("public_id", UUID::class.java)
        }, *internalIds.toTypedArray())
        return result
    }
}
