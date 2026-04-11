package com.aicrafthub.craft.application.port.inbound.version

import com.aicrafthub.craft.application.dto.skill.SkillVersionResult
import java.util.UUID

/**
 * 스킬 버전 이력을 조회한다.
 */
interface GetVersionsUseCase {
    fun getVersions(skillId: UUID): List<SkillVersionResult>
}
