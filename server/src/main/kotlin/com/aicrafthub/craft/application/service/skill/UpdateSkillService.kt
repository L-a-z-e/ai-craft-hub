package com.aicrafthub.craft.application.service.skill

import com.aicrafthub.craft.application.dto.skill.SkillResult
import com.aicrafthub.craft.application.dto.skill.UpdateSkillCommand
import com.aicrafthub.craft.application.dto.skill.UpdateSkillMdCommand
import com.aicrafthub.craft.application.port.inbound.skill.UpdateSkillMdUseCase
import com.aicrafthub.craft.application.port.inbound.skill.UpdateSkillUseCase
import com.aicrafthub.craft.application.port.outbound.component.SkillComponentRepository
import com.aicrafthub.craft.application.port.outbound.skill.SkillRepository
import com.aicrafthub.craft.domain.exception.InvalidComponentException
import com.aicrafthub.craft.domain.exception.SkillNotFoundException
import com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException
import com.aicrafthub.craft.domain.model.shared.CategoryId
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillLicense
import com.aicrafthub.craft.domain.model.skill.Skill
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * 스킬 메타데이터 및 SKILL.md 수정 서비스.
 */
@Service
@Transactional
class UpdateSkillService(
    private val skillRepository: SkillRepository,
    private val skillComponentRepository: SkillComponentRepository,
) : UpdateSkillUseCase,
    UpdateSkillMdUseCase {
    override fun update(
        command: UpdateSkillCommand,
        authorId: UUID,
    ): SkillResult {
        val skill = findOwnedSkill(SkillId(command.skillId), authorId)

        val updated =
            skill.updateMetadata(
                title = command.title ?: skill.title,
                description = command.description ?: skill.description,
                categoryId = command.categoryId?.let { CategoryId(it) } ?: skill.categoryId,
                tags = command.tags ?: skill.tags,
                license =
                    command.license?.let {
                        runCatching { SkillLicense.valueOf(it) }
                            .getOrElse { throw InvalidComponentException("유효하지 않은 라이선스: ${command.license}") }
                    } ?: skill.license,
                price = command.price ?: skill.price,
                previewContent = command.previewContent ?: skill.previewContent,
                thumbnailUrl = command.thumbnailUrl ?: skill.thumbnailUrl,
            )

        val savedSkill = skillRepository.save(updated)
        val components = skillComponentRepository.findBySkillId(savedSkill.id)
        return SkillResult.from(savedSkill, components)
    }

    override fun updateSkillMd(
        command: UpdateSkillMdCommand,
        authorId: UUID,
    ): SkillResult {
        val skill = findOwnedSkill(SkillId(command.skillId), authorId)
        val updated = skill.updateSkillMd(command.content)

        val savedSkill = skillRepository.save(updated)
        val components = skillComponentRepository.findBySkillId(savedSkill.id)
        return SkillResult.from(savedSkill, components)
    }

    private fun findOwnedSkill(
        skillId: SkillId,
        authorId: UUID,
    ): Skill {
        val skill =
            skillRepository.findById(skillId)
                ?: throw SkillNotFoundException(skillId.toString())

        if (skill.authorId != authorId) {
            throw SkillPermissionDeniedException(skillId.toString())
        }
        return skill
    }
}
