package com.aicrafthub.craft.application.port.outbound

import com.aicrafthub.craft.domain.model.SkillVersion
import com.aicrafthub.craft.domain.model.shared.SemanticVersion
import com.aicrafthub.craft.domain.model.shared.SkillId

/**
 * 스킬 버전 저장소. Adapter가 구현한다.
 */
interface SkillVersionRepository {
    fun save(version: SkillVersion): SkillVersion

    fun findBySkillId(skillId: SkillId): List<SkillVersion>

    fun existsBySkillIdAndVersion(
        skillId: SkillId,
        version: SemanticVersion,
    ): Boolean
}
