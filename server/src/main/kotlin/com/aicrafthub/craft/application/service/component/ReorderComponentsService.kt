package com.aicrafthub.craft.application.service.component

import com.aicrafthub.craft.application.dto.component.ReorderComponentsCommand
import com.aicrafthub.craft.application.dto.skill.SkillComponentResult
import com.aicrafthub.craft.application.port.inbound.component.ReorderComponentsUseCase
import com.aicrafthub.craft.application.port.outbound.component.SkillComponentRepository
import com.aicrafthub.craft.application.port.outbound.skill.SkillRepository
import com.aicrafthub.craft.domain.exception.InvalidComponentException
import com.aicrafthub.craft.domain.exception.SkillNotFoundException
import com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException
import com.aicrafthub.craft.domain.model.shared.SkillId
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * 스킬 컴포넌트 순서 변경 서비스.
 * componentIds 순서대로 order_index를 0부터 재할당한다.
 */
@Service
@Transactional
class ReorderComponentsService(
    private val skillRepository: SkillRepository,
    private val skillComponentRepository: SkillComponentRepository,
) : ReorderComponentsUseCase {
    override fun reorder(command: ReorderComponentsCommand): List<SkillComponentResult> {
        val skillId = SkillId(command.skillId)
        val skill = skillRepository.findById(skillId) ?: throw SkillNotFoundException(command.skillId.toString())

        if (skill.authorId != command.authorId) {
            throw SkillPermissionDeniedException(command.skillId.toString())
        }

        val existing = skillComponentRepository.findBySkillId(skillId)
        val existingIds = existing.map { it.id.value }.toSet()
        val requestedIds = command.componentIds.toSet()

        // 요청한 ID 집합과 실제 컴포넌트 ID 집합이 일치해야 한다
        if (existingIds != requestedIds) {
            throw InvalidComponentException(
                "componentIds가 스킬의 컴포넌트 목록과 일치하지 않습니다. " +
                    "누락: ${existingIds - requestedIds}, 불필요: ${requestedIds - existingIds}",
            )
        }

        val componentById = existing.associateBy { it.id.value }

        // 요청 순서대로 order_index를 0부터 재할당하여 저장
        val reordered =
            command.componentIds.mapIndexed { index, componentId ->
                val component = componentById.getValue(componentId)
                skillComponentRepository.save(component.reorder(index))
            }

        return reordered.map { SkillComponentResult.from(it) }
    }
}
