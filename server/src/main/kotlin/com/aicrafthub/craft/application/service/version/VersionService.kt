package com.aicrafthub.craft.application.service.version

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.CommonErrorCode
import com.aicrafthub.craft.application.dto.skill.CreateVersionCommand
import com.aicrafthub.craft.application.dto.skill.SkillVersionResult
import com.aicrafthub.craft.application.port.inbound.version.CreateVersionUseCase
import com.aicrafthub.craft.application.port.outbound.skill.SkillRepository
import com.aicrafthub.craft.application.port.outbound.version.SkillVersionRepository
import com.aicrafthub.craft.domain.exception.SkillNotFoundException
import com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException
import com.aicrafthub.craft.domain.exception.VersionConflictException
import com.aicrafthub.craft.domain.model.shared.BumpType
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.version.SkillVersion
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * 스킬 버전 수동 생성 서비스.
 */
@Service
@Transactional
class VersionService(
    private val skillRepository: SkillRepository,
    private val skillVersionRepository: SkillVersionRepository,
) : CreateVersionUseCase {
    override fun createVersion(
        command: CreateVersionCommand,
        authorId: UUID,
    ): SkillVersionResult {
        val skillId = SkillId(command.skillId)
        val skill =
            skillRepository.findById(skillId)
                ?: throw SkillNotFoundException(skillId.toString())

        if (skill.authorId != authorId) {
            throw SkillPermissionDeniedException(skillId.toString())
        }

        val bumpType =
            runCatching { BumpType.valueOf(command.bumpType.uppercase()) }
                .getOrElse { throw BusinessException(CommonErrorCode.INVALID_INPUT) }
        val newVersion = skill.version.bump(bumpType)

        if (skillVersionRepository.existsBySkillIdAndVersion(skillId, newVersion)) {
            throw VersionConflictException(newVersion.value)
        }

        // 스킬 버전 업데이트
        val updatedSkill = skill.bumpVersion(bumpType)
        skillRepository.save(updatedSkill)

        // 버전 스냅샷 생성
        val versionSnapshot =
            SkillVersion.create(
                skillId = skillId,
                version = newVersion,
                content = skill.skillMd ?: "",
                changelog = command.changelog,
            )
        val savedVersion = skillVersionRepository.save(versionSnapshot)

        return SkillVersionResult.from(savedVersion)
    }
}
