package com.aicrafthub.craft.application.service.skill

import com.aicrafthub.craft.application.dto.skill.ExportResult
import com.aicrafthub.craft.application.dto.skill.ImportSkillMdCommand
import com.aicrafthub.craft.application.dto.skill.SkillResult
import com.aicrafthub.craft.application.port.inbound.skill.ExportSkillMdUseCase
import com.aicrafthub.craft.application.port.inbound.skill.ImportSkillMdUseCase
import com.aicrafthub.craft.application.port.outbound.component.SkillComponentRepository
import com.aicrafthub.craft.application.port.outbound.skill.SkillMdParserPort
import com.aicrafthub.craft.application.port.outbound.skill.SkillRepository
import com.aicrafthub.craft.domain.exception.SkillNotFoundException
import com.aicrafthub.craft.domain.model.component.SkillComponent
import com.aicrafthub.craft.domain.model.shared.ComponentType
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillLicense
import com.aicrafthub.craft.domain.model.shared.SkillStatus
import com.aicrafthub.craft.domain.model.skill.Skill
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * SKILL.md 임포트/익스포트 서비스.
 */
@Service
@Transactional
class ImportExportService(
    private val skillRepository: SkillRepository,
    private val skillComponentRepository: SkillComponentRepository,
    private val skillMdParserPort: SkillMdParserPort,
) : ImportSkillMdUseCase,
    ExportSkillMdUseCase {
    override fun importSkillMd(
        command: ImportSkillMdCommand,
        authorId: UUID,
    ): SkillResult {
        val parseResult = skillMdParserPort.parse(command.content)
        val metadata = parseResult.metadata

        val license =
            metadata.license?.let {
                runCatching { SkillLicense.valueOf(it) }.getOrDefault(SkillLicense.FREE_OPEN)
            } ?: SkillLicense.FREE_OPEN

        val skill =
            Skill.create(
                authorId = authorId,
                title = metadata.name,
                description = metadata.description,
                tags = metadata.tags,
                license = license,
            )
        val skillWithMd = skill.updateSkillMd(command.content)
        val savedSkill = skillRepository.save(skillWithMd)

        val components =
            parseResult.components.mapIndexed { index, parsed ->
                val componentType =
                    runCatching {
                        ComponentType.valueOf(parsed.type.uppercase())
                    }.getOrDefault(ComponentType.PROMPT)

                SkillComponent.create(
                    skillId = savedSkill.id,
                    type = componentType,
                    content = parsed.content,
                    orderIndex = index,
                )
            }
        val savedComponents = components.map { skillComponentRepository.save(it) }

        return SkillResult.from(savedSkill, savedComponents)
    }

    @Transactional(readOnly = true)
    override fun exportSkillMd(skillId: UUID): ExportResult {
        val id = SkillId(skillId)
        val skill =
            skillRepository.findById(id)
                ?: throw SkillNotFoundException(skillId.toString())

        if (skill.status != SkillStatus.PUBLISHED) {
            throw SkillNotFoundException(skillId.toString())
        }

        val components = skillComponentRepository.findBySkillId(id)
        val content = skillMdParserPort.generate(skill, components)

        val fileName = "${skill.title.lowercase().replace(" ", "-")}.skill.md"
        return ExportResult(content = content, fileName = fileName)
    }
}
