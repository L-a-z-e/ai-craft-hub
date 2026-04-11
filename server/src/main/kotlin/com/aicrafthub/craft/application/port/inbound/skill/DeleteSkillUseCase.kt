package com.aicrafthub.craft.application.port.inbound.skill

import java.util.UUID

/**
 * 스킬 삭제 (DRAFT 상태만 허용).
 *
 * PUBLISHED/ARCHIVED 상태의 스킬은 삭제할 수 없다 → 409 Conflict.
 * 소유자만 삭제 가능.
 *
 * @throws com.aicrafthub.craft.domain.exception.SkillNotFoundException 스킬이 존재하지 않는 경우
 * @throws com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException 소유자가 아닌 경우
 * @throws com.aicrafthub.craft.domain.exception.InvalidSkillStateException DRAFT가 아닌 상태에서 삭제 시도
 */
interface DeleteSkillUseCase {
    fun delete(
        skillId: UUID,
        authorId: UUID,
    )
}
