package com.aicrafthub.craft.application.port.inbound.skill

import com.aicrafthub.craft.application.dto.skill.CreateSkillCommand
import com.aicrafthub.craft.application.dto.skill.SkillResult
import java.util.UUID

/**
 * 새 스킬을 생성한다.
 *
 * 제목, 설명, 라이선스 등 기본 정보로 DRAFT 상태의 스킬을 만든다.
 * templateType이 지정되면 해당 유형에 맞는 기본 컴포넌트를 함께 생성한다.
 */
interface CreateSkillUseCase {
    fun create(
        command: CreateSkillCommand,
        authorId: UUID,
    ): SkillResult
}
