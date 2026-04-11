package com.aicrafthub.craft.application.service.component

import com.aicrafthub.craft.application.dto.component.CreateComponentCommand
import com.aicrafthub.craft.application.dto.component.UpdateComponentCommand
import com.aicrafthub.craft.application.dto.skill.SkillComponentResult
import com.aicrafthub.craft.application.port.inbound.component.ManageComponentUseCase
import com.aicrafthub.craft.application.port.outbound.component.SkillComponentRepository
import com.aicrafthub.craft.application.port.outbound.skill.SkillRepository
import com.aicrafthub.craft.domain.exception.InvalidComponentException
import com.aicrafthub.craft.domain.exception.SkillNotFoundException
import com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException
import com.aicrafthub.craft.domain.model.component.SkillComponent
import com.aicrafthub.craft.domain.model.shared.ComponentType
import com.aicrafthub.craft.domain.model.shared.SkillComponentId
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * 스킬 컴포넌트 CRUD 서비스.
 */
@Service
@Transactional
class ComponentService(
    private val skillRepository: SkillRepository,
    private val skillComponentRepository: SkillComponentRepository,
) : ManageComponentUseCase {
    override fun createComponent(
        command: CreateComponentCommand,
        authorId: UUID,
    ): SkillComponentResult {
        val skillId = SkillId(command.skillId)
        verifyOwnership(skillId, authorId)

        val componentType = parseComponentType(command.type)

        val component =
            SkillComponent.create(
                skillId = skillId,
                type = componentType,
                content = command.content,
                orderIndex = command.orderIndex,
            )
        val saved = skillComponentRepository.save(component)
        return SkillComponentResult.from(saved)
    }

    override fun updateComponent(
        command: UpdateComponentCommand,
        authorId: UUID,
    ): SkillComponentResult {
        val componentId = SkillComponentId(command.componentId)
        val component =
            skillComponentRepository.findById(componentId)
                ?: throw InvalidComponentException("컴포넌트를 찾을 수 없습니다: ${command.componentId}")

        verifyOwnership(component.skillId, authorId)

        var updated = component
        if (command.content != null) {
            updated = updated.updateContent(command.content)
        }
        if (command.orderIndex != null) {
            updated = updated.reorder(command.orderIndex)
        }

        val saved = skillComponentRepository.save(updated)
        return SkillComponentResult.from(saved)
    }

    override fun deleteComponent(
        componentId: UUID,
        authorId: UUID,
    ) {
        val compId = SkillComponentId(componentId)
        val component =
            skillComponentRepository.findById(compId)
                ?: throw InvalidComponentException("컴포넌트를 찾을 수 없습니다: $componentId")

        verifyOwnership(component.skillId, authorId)
        skillComponentRepository.deleteById(compId)
    }

    @Transactional(readOnly = true)
    override fun getComponents(skillId: UUID): List<SkillComponentResult> {
        // 공개 엔드포인트: PUBLISHED 상태 스킬의 컴포넌트만 노출.
        // DRAFT/ARCHIVED 컴포넌트 누출 방지 (소유자는 SkillController.getSkillForEdit 사용).
        val skill =
            skillRepository.findById(SkillId(skillId))
                ?: throw SkillNotFoundException(skillId.toString())
        if (skill.status != SkillStatus.PUBLISHED) {
            throw SkillNotFoundException(skillId.toString())
        }
        val components = skillComponentRepository.findBySkillId(SkillId(skillId))
        return components.map { SkillComponentResult.from(it) }
    }

    private fun verifyOwnership(
        skillId: SkillId,
        authorId: UUID,
    ) {
        val skill =
            skillRepository.findById(skillId)
                ?: throw SkillNotFoundException(skillId.toString())

        if (skill.authorId != authorId) {
            throw SkillPermissionDeniedException(skillId.toString())
        }
    }

    private fun parseComponentType(type: String): ComponentType =
        runCatching { ComponentType.valueOf(type.uppercase()) }
            .getOrElse {
                throw InvalidComponentException(
                    "유효하지 않은 컴포넌트 타입: $type (허용: ${ComponentType.entries.joinToString()})",
                )
            }
}
