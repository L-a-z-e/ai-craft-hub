package com.aicrafthub.craft.application.port.inbound.skill

import com.aicrafthub.craft.application.dto.skill.SkillResult
import com.aicrafthub.craft.application.dto.skill.UpdateSkillCommand
import java.util.UUID

/**
 * 스킬 메타데이터를 수정한다.
 *
 * 소유자만 수정 가능하며, 변경된 필드만 반영한다.
 *
 * @throws com.aicrafthub.craft.domain.exception.SkillNotFoundException 스킬이 존재하지 않는 경우
 * @throws com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException 소유자가 아닌 경우
 */
interface UpdateSkillUseCase {
    fun update(
        command: UpdateSkillCommand,
        authorId: UUID,
    ): SkillResult
}
