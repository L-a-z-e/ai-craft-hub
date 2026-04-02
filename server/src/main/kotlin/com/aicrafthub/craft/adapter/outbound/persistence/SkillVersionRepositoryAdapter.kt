package com.aicrafthub.craft.adapter.outbound.persistence

import com.aicrafthub.craft.application.port.outbound.SkillVersionRepository
import com.aicrafthub.craft.domain.model.SemanticVersion
import com.aicrafthub.craft.domain.model.SkillId
import com.aicrafthub.craft.domain.model.SkillVersion
import org.springframework.stereotype.Repository

/**
 * 스킬 버전 저장소 Adapter. SkillVersionRepository 포트를 구현한다.
 */
@Repository
class SkillVersionRepositoryAdapter(
    private val jpaRepository: SkillVersionJpaRepository,
) : SkillVersionRepository {
    override fun save(version: SkillVersion): SkillVersion {
        val entity = version.toJpaEntity()
        return jpaRepository.save(entity).toDomain()
    }

    override fun findBySkillId(skillId: SkillId): List<SkillVersion> =
        jpaRepository
            .findBySkillIdOrderByCreatedAtDesc(skillId.value)
            .map { it.toDomain() }

    override fun existsBySkillIdAndVersion(
        skillId: SkillId,
        version: SemanticVersion,
    ): Boolean = jpaRepository.existsBySkillIdAndVersion(skillId.value, version.value)
}
