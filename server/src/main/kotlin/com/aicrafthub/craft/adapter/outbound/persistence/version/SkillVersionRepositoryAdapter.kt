package com.aicrafthub.craft.adapter.outbound.persistence.version

import com.aicrafthub.craft.application.port.outbound.version.SkillVersionRepository
import com.aicrafthub.craft.domain.model.shared.SemanticVersion
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.version.SkillVersion
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

/**
 * 스킬 버전 저장소 Adapter. SkillVersionRepository 포트를 구현한다.
 */
@Repository
class SkillVersionRepositoryAdapter(
    private val jpaRepository: SkillVersionJpaRepository,
    private val jdbcTemplate: JdbcTemplate,
    private val skillVersionMapper: SkillVersionMapper,
) : SkillVersionRepository {
    override fun save(version: SkillVersion): SkillVersion {
        val skillInternalId = resolveSkillInternalId(version.skillId.value) ?: 0L
        val entity = with(skillVersionMapper) { version.toJpaEntity(skillInternalId) }
        return with(skillVersionMapper) { jpaRepository.save(entity).toDomain(version.skillId) }
    }

    override fun findBySkillId(skillId: SkillId): List<SkillVersion> {
        val internalId = resolveSkillInternalId(skillId.value) ?: return emptyList()
        return jpaRepository
            .findBySkillIdOrderByCreatedAtDesc(internalId)
            .map { with(skillVersionMapper) { it.toDomain(skillId) } }
    }

    override fun existsBySkillIdAndVersion(
        skillId: SkillId,
        version: SemanticVersion,
    ): Boolean {
        val internalId = resolveSkillInternalId(skillId.value) ?: return false
        return jpaRepository.existsBySkillIdAndVersion(internalId, version.value)
    }

    /** skills.public_id(UUID) → skills.id(Long) */
    private fun resolveSkillInternalId(publicId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM skills WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                publicId,
            ).firstOrNull()
}
