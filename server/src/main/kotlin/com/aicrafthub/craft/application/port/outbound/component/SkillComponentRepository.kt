package com.aicrafthub.craft.application.port.outbound.component

import com.aicrafthub.craft.domain.model.component.SkillComponent
import com.aicrafthub.craft.domain.model.shared.SkillComponentId
import com.aicrafthub.craft.domain.model.shared.SkillId

/**
 * 스킬 컴포넌트 저장소. Adapter가 구현한다.
 */
interface SkillComponentRepository {
    fun save(component: SkillComponent): SkillComponent

    fun findBySkillId(skillId: SkillId): List<SkillComponent>

    fun findById(id: SkillComponentId): SkillComponent?

    fun deleteById(id: SkillComponentId)

    fun deleteBySkillId(skillId: SkillId)
}
