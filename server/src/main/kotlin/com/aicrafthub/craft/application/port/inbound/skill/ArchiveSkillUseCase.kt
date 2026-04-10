package com.aicrafthub.craft.application.port.inbound.skill

import com.aicrafthub.craft.application.dto.skill.ArchiveSkillCommand
import com.aicrafthub.craft.application.dto.skill.SkillResult
import java.util.UUID

/**
 * 스킬을 보관한다 (PUBLISHED -> ARCHIVED).
 *
 * @throws com.aicrafthub.craft.domain.exception.SkillNotFoundException 스킬이 존재하지 않는 경우
 * @throws com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException 소유자가 아닌 경우
 * @throws com.aicrafthub.craft.domain.exception.InvalidSkillStateException 상태 전이 불가능한 경우
 */
interface ArchiveSkillUseCase {
    fun archive(
        command: ArchiveSkillCommand,
        authorId: UUID,
    ): SkillResult
}
