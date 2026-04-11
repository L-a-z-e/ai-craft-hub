package com.aicrafthub.craft.application.port.inbound.component

import com.aicrafthub.craft.application.dto.component.ReorderComponentsCommand
import com.aicrafthub.craft.application.dto.skill.SkillComponentResult

/**
 * 스킬 컴포넌트 순서 변경.
 *
 * componentIds 순서대로 order_index를 0부터 재할당한다.
 * 요청한 componentIds가 해당 스킬의 컴포넌트와 일치하지 않으면 400.
 * 소유자만 변경 가능.
 *
 * @throws com.aicrafthub.craft.domain.exception.SkillNotFoundException 스킬이 존재하지 않는 경우
 * @throws com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException 소유자가 아닌 경우
 * @throws com.aicrafthub.craft.domain.exception.InvalidComponentException componentIds가 불일치하는 경우
 */
interface ReorderComponentsUseCase {
    fun reorder(command: ReorderComponentsCommand): List<SkillComponentResult>
}
