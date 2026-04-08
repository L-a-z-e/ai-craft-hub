package com.aicrafthub.craft.adapter.outbound.persistence

import com.aicrafthub.craft.application.port.outbound.SkillComponentRepository
import com.aicrafthub.craft.domain.model.SkillComponent
import com.aicrafthub.craft.domain.model.SkillComponentId
import com.aicrafthub.craft.domain.model.SkillId
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

/**
 * 스킬 컴포넌트 저장소 Adapter. SkillComponentRepository 포트를 구현한다.
 */
@Repository
class SkillComponentRepositoryAdapter(
    private val jpaRepository: SkillComponentJpaRepository,
    private val jdbcTemplate: JdbcTemplate,
) : SkillComponentRepository {
    override fun save(component: SkillComponent): SkillComponent {
        val skillInternalId = resolveSkillInternalId(component.skillId.value) ?: 0L
        val entity = component.toJpaEntity(skillInternalId)
        val saved = jpaRepository.save(entity)
        return saved.toDomain(component.skillId)
    }

    override fun findBySkillId(skillId: SkillId): List<SkillComponent> {
        val internalId = resolveSkillInternalId(skillId.value) ?: return emptyList()
        return jpaRepository
            .findBySkillIdOrderByOrderIndex(internalId)
            .map { it.toDomain(skillId) }
    }

    override fun findById(id: SkillComponentId): SkillComponent? {
        val entity = jpaRepository.findByPublicId(id.value) ?: return null
        val skillPublicId = resolveSkillPublicId(entity.skillId) ?: return null
        return entity.toDomain(skillPublicId)
    }

    override fun deleteById(id: SkillComponentId) {
        val entity = jpaRepository.findByPublicId(id.value) ?: return
        jpaRepository.deleteById(entity.id)
    }

    override fun deleteBySkillId(skillId: SkillId) {
        val internalId = resolveSkillInternalId(skillId.value) ?: return
        jpaRepository.deleteBySkillId(internalId)
    }

    /** skills.public_id(UUID) → skills.id(Long) 조회 */
    private fun resolveSkillInternalId(publicId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM skills WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                publicId,
            ).firstOrNull()

    /** skills.id(Long) → SkillId(UUID) 조회 */
    private fun resolveSkillPublicId(internalId: Long): SkillId? =
        jdbcTemplate
            .query(
                "SELECT public_id FROM skills WHERE id = ?",
                { rs, _ -> rs.getObject("public_id", UUID::class.java) },
                internalId,
            ).firstOrNull()
            ?.let { SkillId(it) }
}
