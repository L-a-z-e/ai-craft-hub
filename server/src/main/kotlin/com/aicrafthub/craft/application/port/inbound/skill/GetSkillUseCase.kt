package com.aicrafthub.craft.application.port.inbound.skill

import com.aicrafthub.craft.application.dto.skill.SkillResult
import java.util.UUID

/**
 * 스킬 상세 정보를 조회한다.
 *
 * @throws com.aicrafthub.craft.domain.exception.SkillNotFoundException 스킬이 존재하지 않는 경우
 */
interface GetSkillUseCase {
    /**
     * ID로 스킬을 조회한다. 공개 조회용.
     */
    fun getById(skillId: UUID): SkillResult

    /**
     * ID로 스킬을 조회한다. 소유자 전용 (DRAFT 포함).
     *
     * @throws com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException 소유자가 아닌 경우
     */
    fun getByIdForOwner(
        skillId: UUID,
        authorId: UUID,
    ): SkillResult
}
