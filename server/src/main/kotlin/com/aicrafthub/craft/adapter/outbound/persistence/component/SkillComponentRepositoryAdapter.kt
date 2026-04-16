package com.aicrafthub.craft.adapter.outbound.persistence.component

import com.aicrafthub.craft.application.port.outbound.component.SkillComponentRepository
import com.aicrafthub.craft.domain.model.component.SkillComponent
import com.aicrafthub.craft.domain.model.shared.SkillComponentId
import com.aicrafthub.craft.domain.model.shared.SkillId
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
    private val skillComponentMapper: SkillComponentMapper,
) : SkillComponentRepository {
    override fun save(component: SkillComponent): SkillComponent {
        val skillInternalId = resolveSkillInternalId(component.skillId.value) ?: 0L
        // 기존 엔티티가 있으면 Long id를 재사용하여 INSERT 대신 UPDATE가 실행되도록 한다.
        val existingId = jpaRepository.findByPublicId(component.id.value)?.id ?: 0L
        val entity = with(skillComponentMapper) { component.toJpaEntity(skillInternalId, existingId) }
        val saved = jpaRepository.save(entity)
        return with(skillComponentMapper) { saved.toDomain(component.skillId) }
    }

    override fun findBySkillId(skillId: SkillId): List<SkillComponent> {
        val internalId = resolveSkillInternalId(skillId.value) ?: return emptyList()
        return jpaRepository
            .findBySkillIdOrderByOrderIndex(internalId)
            .map { with(skillComponentMapper) { it.toDomain(skillId) } }
    }

    override fun findById(id: SkillComponentId): SkillComponent? {
        val entity = jpaRepository.findByPublicId(id.value) ?: return null
        val skillPublicId = resolveSkillPublicId(entity.skillId) ?: return null
        return with(skillComponentMapper) { entity.toDomain(skillPublicId) }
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
