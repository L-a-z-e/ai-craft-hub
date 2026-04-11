package com.aicrafthub.craft.application.port.inbound.component

import com.aicrafthub.craft.application.dto.component.CreateComponentCommand
import com.aicrafthub.craft.application.dto.component.UpdateComponentCommand
import com.aicrafthub.craft.application.dto.skill.SkillComponentResult
import java.util.UUID

/**
 * 스킬 컴포넌트 CRUD를 관리한다.
 *
 * 모든 변경 작업은 소유자만 수행 가능하다.
 *
 * @throws com.aicrafthub.craft.domain.exception.SkillNotFoundException 스킬이 존재하지 않는 경우
 * @throws com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException 소유자가 아닌 경우
 * @throws com.aicrafthub.craft.domain.exception.InvalidComponentException 컴포넌트가 유효하지 않은 경우
 */
interface ManageComponentUseCase {
    /**
     * 스킬에 컴포넌트를 추가한다.
     */
    fun createComponent(
        command: CreateComponentCommand,
        authorId: UUID,
    ): SkillComponentResult

    /**
     * 컴포넌트를 수정한다.
     */
    fun updateComponent(
        command: UpdateComponentCommand,
        authorId: UUID,
    ): SkillComponentResult

    /**
     * 컴포넌트를 삭제한다.
     */
    fun deleteComponent(
        componentId: UUID,
        authorId: UUID,
    )

    /**
     * 스킬의 모든 컴포넌트를 조회한다.
     */
    fun getComponents(skillId: UUID): List<SkillComponentResult>
}
