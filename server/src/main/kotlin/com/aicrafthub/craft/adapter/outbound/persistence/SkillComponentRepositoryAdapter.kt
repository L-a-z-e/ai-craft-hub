package com.aicrafthub.craft.adapter.outbound.persistence

import com.aicrafthub.craft.application.port.outbound.SkillComponentRepository
import com.aicrafthub.craft.domain.model.SkillComponent
import com.aicrafthub.craft.domain.model.SkillComponentId
import com.aicrafthub.craft.domain.model.SkillId
import org.springframework.stereotype.Repository

/**
 * 스킬 컴포넌트 저장소 Adapter. SkillComponentRepository 포트를 구현한다.
 */
@Repository
class SkillComponentRepositoryAdapter(
    private val jpaRepository: SkillComponentJpaRepository,
) : SkillComponentRepository {
    override fun save(component: SkillComponent): SkillComponent {
        val entity = component.toJpaEntity()
        return jpaRepository.save(entity).toDomain()
    }

    override fun findBySkillId(skillId: SkillId): List<SkillComponent> =
        jpaRepository
            .findBySkillIdOrderByOrderIndex(skillId.value)
            .map { it.toDomain() }

    override fun findById(id: SkillComponentId): SkillComponent? =
        jpaRepository
            .findById(id.value)
            .orElse(null)
            ?.toDomain()

    override fun deleteById(id: SkillComponentId) {
        jpaRepository.deleteById(id.value)
    }

    override fun deleteBySkillId(skillId: SkillId) {
        jpaRepository.deleteBySkillId(skillId.value)
    }
}
