package com.aicrafthub.craft.application.port.inbound.skill

import com.aicrafthub.craft.application.dto.skill.SkillResult
import com.aicrafthub.craft.application.dto.skill.UpdateSkillMdCommand
import java.util.UUID

/**
 * SKILL.md 원본 텍스트를 수정한다.
 *
 * @throws com.aicrafthub.craft.domain.exception.SkillNotFoundException 스킬이 존재하지 않는 경우
 * @throws com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException 소유자가 아닌 경우
 */
interface UpdateSkillMdUseCase {
    fun updateSkillMd(
        command: UpdateSkillMdCommand,
        authorId: UUID,
    ): SkillResult
}
