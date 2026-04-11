package com.aicrafthub.craft.application.service.skill

import com.aicrafthub.common.adapter.config.CacheConfig
import com.aicrafthub.craft.application.dto.skill.ArchiveSkillCommand
import com.aicrafthub.craft.application.dto.skill.SkillResult
import com.aicrafthub.craft.application.port.inbound.skill.ArchiveSkillUseCase
import com.aicrafthub.craft.application.port.outbound.component.SkillComponentRepository
import com.aicrafthub.craft.application.port.outbound.skill.SkillRepository
import com.aicrafthub.craft.domain.exception.SkillNotFoundException
import com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillStatus
import com.aicrafthub.craft.domain.service.SkillDomainService
import org.springframework.cache.annotation.CacheEvict
import org.springframework.cache.annotation.Caching
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * 스킬 보관(아카이브) 서비스.
 */
@Service
@Transactional
class ArchiveSkillService(
    private val skillRepository: SkillRepository,
    private val skillComponentRepository: SkillComponentRepository,
    private val skillDomainService: SkillDomainService,
) : ArchiveSkillUseCase {
    @Caching(
        evict = [
            CacheEvict(cacheNames = [CacheConfig.SKILL_DETAIL], key = "#command.skillId"),
            CacheEvict(cacheNames = [CacheConfig.SIMILAR_SKILLS], allEntries = true),
        ],
    )
    override fun archive(
        command: ArchiveSkillCommand,
        authorId: UUID,
    ): SkillResult {
        val skillId = SkillId(command.skillId)
        val skill =
            skillRepository.findById(skillId)
                ?: throw SkillNotFoundException(skillId.toString())

        if (skill.authorId != authorId) {
            throw SkillPermissionDeniedException(skillId.toString())
        }

        skillDomainService.validateStatusTransition(skill.status, SkillStatus.ARCHIVED)

        val archivedSkill = skill.archive()
        val savedSkill = skillRepository.save(archivedSkill)

        val components = skillComponentRepository.findBySkillId(savedSkill.id)
        return SkillResult.from(savedSkill, components)
    }
}
