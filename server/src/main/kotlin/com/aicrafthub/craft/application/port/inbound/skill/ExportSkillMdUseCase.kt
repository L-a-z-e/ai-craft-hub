package com.aicrafthub.craft.application.port.inbound.skill

import com.aicrafthub.craft.application.dto.skill.ExportResult
import java.util.UUID

/**
 * 스킬을 SKILL.md 포맷으로 익스포트한다.
 *
 * @throws com.aicrafthub.craft.domain.exception.SkillNotFoundException 스킬이 존재하지 않는 경우
 */
interface ExportSkillMdUseCase {
    fun exportSkillMd(skillId: UUID): ExportResult
}
