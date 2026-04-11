package com.aicrafthub.craft.application.port.inbound.skill

import com.aicrafthub.craft.application.dto.skill.PublishSkillCommand
import com.aicrafthub.craft.application.dto.skill.SkillResult
import java.util.UUID

/**
 * 스킬을 게시한다 (DRAFT -> PUBLISHED).
 *
 * 게시 요구사항(제목, 설명, Prompt 컴포넌트)과 기본 품질을 검증한다.
 * 첫 게시 시 버전을 1.0.0으로 설정하고, 이후 게시 시 patch를 자동 증가한다.
 *
 * @throws com.aicrafthub.craft.domain.exception.SkillNotFoundException 스킬이 존재하지 않는 경우
 * @throws com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException 소유자가 아닌 경우
 * @throws com.aicrafthub.craft.domain.exception.InvalidSkillStateException 상태 전이 불가능한 경우
 * @throws com.aicrafthub.craft.domain.exception.PublishRequirementException 게시 요구사항 미충족
 */
interface PublishSkillUseCase {
    fun publish(
        command: PublishSkillCommand,
        authorId: UUID,
    ): SkillResult
}
