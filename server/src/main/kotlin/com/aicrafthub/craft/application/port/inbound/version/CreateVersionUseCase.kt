package com.aicrafthub.craft.application.port.inbound.version

import com.aicrafthub.craft.application.dto.skill.CreateVersionCommand
import com.aicrafthub.craft.application.dto.skill.SkillVersionResult
import java.util.UUID

/**
 * 스킬 버전을 수동으로 생성한다.
 *
 * @throws com.aicrafthub.craft.domain.exception.SkillNotFoundException 스킬이 존재하지 않는 경우
 * @throws com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException 소유자가 아닌 경우
 * @throws com.aicrafthub.craft.domain.exception.VersionConflictException 이미 존재하는 버전
 */
interface CreateVersionUseCase {
    fun createVersion(
        command: CreateVersionCommand,
        authorId: UUID,
    ): SkillVersionResult
}
