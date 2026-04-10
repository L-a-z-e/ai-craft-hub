package com.aicrafthub.craft.application.service.skill

import com.aicrafthub.craft.application.dto.skill.CreateSkillCommand
import com.aicrafthub.craft.application.dto.skill.SkillResult
import com.aicrafthub.craft.application.port.inbound.skill.CreateSkillUseCase
import com.aicrafthub.craft.application.port.outbound.category.CategoryRepository
import com.aicrafthub.craft.application.port.outbound.component.SkillComponentRepository
import com.aicrafthub.craft.application.port.outbound.skill.SkillRepository
import com.aicrafthub.craft.application.port.outbound.skill.SkillTemplatePort
import com.aicrafthub.craft.domain.exception.InvalidComponentException
import com.aicrafthub.craft.domain.model.component.SkillComponent
import com.aicrafthub.craft.domain.model.shared.CategoryId
import com.aicrafthub.craft.domain.model.shared.ComponentType
import com.aicrafthub.craft.domain.model.shared.SkillLicense
import com.aicrafthub.craft.domain.model.skill.Skill
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * 스킬 생성 서비스.
 */
@Service
@Transactional
class CreateSkillService(
    private val skillRepository: SkillRepository,
    private val skillComponentRepository: SkillComponentRepository,
    private val categoryRepository: CategoryRepository,
    private val skillTemplatePort: SkillTemplatePort,
) : CreateSkillUseCase {
    override fun create(
        command: CreateSkillCommand,
        authorId: UUID,
    ): SkillResult {
        val categoryId =
            command.categoryId?.let { id ->
                val catId = CategoryId(id)
                categoryRepository.findById(catId)
                    ?: throw IllegalArgumentException("존재하지 않는 카테고리: $id")
                catId
            }

        val license =
            runCatching { SkillLicense.valueOf(command.license) }
                .getOrElse { throw InvalidComponentException("유효하지 않은 라이선스: ${command.license}") }

        val skill =
            Skill.create(
                authorId = authorId,
                title = command.title,
                description = command.description,
                categoryId = categoryId,
                tags = command.tags,
                license = license,
                price = command.price,
                previewContent = command.previewContent,
            )
        val savedSkill = skillRepository.save(skill)

        val components = createTemplateComponents(command.templateType, savedSkill)
        components.forEach { skillComponentRepository.save(it) }

        return SkillResult.from(savedSkill, components)
    }

    private fun createTemplateComponents(
        templateType: String?,
        skill: Skill,
    ): List<SkillComponent> {
        if (templateType == null) return emptyList()

        val definition = skillTemplatePort.findTemplate(templateType) ?: return emptyList()

        return definition.components.mapIndexed { index, component ->
            val componentType =
                runCatching { ComponentType.valueOf(component.type) }
                    .getOrElse { throw InvalidComponentException("유효하지 않은 컴포넌트 타입: ${component.type}") }
            SkillComponent.create(
                skillId = skill.id,
                type = componentType,
                content = component.content,
                orderIndex = index,
            )
        }
    }
}
