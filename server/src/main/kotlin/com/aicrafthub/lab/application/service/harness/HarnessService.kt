package com.aicrafthub.lab.application.service.harness

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.lab.application.dto.harness.HarnessDetailResult
import com.aicrafthub.lab.application.dto.harness.HarnessResult
import com.aicrafthub.lab.application.port.inbound.harness.HarnessListResult
import com.aicrafthub.lab.application.port.inbound.harness.HarnessUseCase
import com.aicrafthub.lab.application.port.outbound.LabSkillInfoPort
import com.aicrafthub.lab.application.port.outbound.LabUserInfoPort
import com.aicrafthub.lab.application.port.outbound.harness.HarnessRepository
import com.aicrafthub.lab.domain.model.harness.Harness
import com.aicrafthub.lab.domain.model.harness.HarnessId
import com.aicrafthub.lab.domain.model.harness.HarnessSkillBinding
import com.aicrafthub.lab.domain.model.harness.HarnessStatus
import com.aicrafthub.lab.domain.model.shared.LabErrorCode
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class HarnessService(
    private val harnessRepository: HarnessRepository,
    private val skillInfoPort: LabSkillInfoPort,
    private val userInfoPort: LabUserInfoPort,
) : HarnessUseCase {
    override fun create(
        name: String,
        description: String?,
        userId: UUID,
    ): HarnessResult {
        val harness = Harness.create(creatorId = userId, name = name, description = description)
        val saved = harnessRepository.save(harness)
        val nickname = userInfoPort.getNickname(userId)
        return HarnessResult.from(saved, nickname)
    }

    override fun update(
        harnessId: UUID,
        name: String,
        description: String?,
        userId: UUID,
    ): HarnessResult {
        val harness = findAndCheckOwnership(harnessId, userId)
        val updated = harness.update(name = name, description = description)
        val saved = harnessRepository.save(updated)
        val nickname = userInfoPort.getNickname(userId)
        return HarnessResult.from(saved, nickname)
    }

    override fun addSkill(
        harnessId: UUID,
        skillId: UUID,
        orderIndex: Int,
        configuration: Map<String, Any>,
        userId: UUID,
    ): HarnessDetailResult {
        val harness = findAndCheckOwnership(harnessId, userId)

        if (harness.skills.size >= Harness.maxSkills()) {
            throw BusinessException(LabErrorCode.HARNESS_SKILL_LIMIT)
        }
        if (harness.skills.any { it.skillId == skillId }) {
            throw BusinessException(LabErrorCode.DUPLICATE_HARNESS_SKILL)
        }
        if (!skillInfoPort.existsPublished(skillId)) {
            throw BusinessException(LabErrorCode.SKILL_NOT_FOUND)
        }

        val binding = HarnessSkillBinding(skillId = skillId, orderIndex = orderIndex, configuration = configuration)
        val updated = harness.addSkill(binding)
        val saved = harnessRepository.save(updated)
        return buildDetailResult(saved)
    }

    override fun removeSkill(
        harnessId: UUID,
        skillId: UUID,
        userId: UUID,
    ): HarnessDetailResult {
        val harness = findAndCheckOwnership(harnessId, userId)
        val updated = harness.removeSkill(skillId)
        val saved = harnessRepository.save(updated)
        return buildDetailResult(saved)
    }

    override fun publish(
        harnessId: UUID,
        userId: UUID,
    ): HarnessResult {
        val harness = findAndCheckOwnership(harnessId, userId)
        if (harness.status != HarnessStatus.DRAFT) {
            throw BusinessException(LabErrorCode.INVALID_HARNESS_STATE)
        }
        if (harness.skills.isEmpty()) {
            throw BusinessException(LabErrorCode.PUBLISH_REQUIREMENT_NOT_MET)
        }
        val published = harness.publish()
        val saved = harnessRepository.save(published)
        val nickname = userInfoPort.getNickname(userId)
        return HarnessResult.from(saved, nickname)
    }

    override fun archive(
        harnessId: UUID,
        userId: UUID,
    ) {
        val harness = findAndCheckOwnership(harnessId, userId)
        if (harness.status != HarnessStatus.PUBLISHED) {
            throw BusinessException(LabErrorCode.INVALID_HARNESS_STATE)
        }
        val archived = harness.archive()
        harnessRepository.save(archived)
    }

    override fun delete(
        harnessId: UUID,
        userId: UUID,
    ) {
        val harness = findAndCheckOwnership(harnessId, userId)
        if (harness.status == HarnessStatus.PUBLISHED) {
            throw BusinessException(LabErrorCode.INVALID_HARNESS_STATE)
        }
        harnessRepository.delete(HarnessId(harnessId))
    }

    @Transactional(readOnly = true)
    override fun getById(
        harnessId: UUID,
        currentUserId: UUID?,
    ): HarnessDetailResult {
        val harness =
            harnessRepository.findById(HarnessId(harnessId))
                ?: throw BusinessException(LabErrorCode.HARNESS_NOT_FOUND)
        // 비소유자는 PUBLISHED만 조회 가능
        if (harness.creatorId != currentUserId && harness.status != HarnessStatus.PUBLISHED) {
            throw BusinessException(LabErrorCode.HARNESS_NOT_FOUND)
        }
        return buildDetailResult(harness)
    }

    @Transactional(readOnly = true)
    override fun getMyHarnesses(
        userId: UUID,
        page: Int,
        size: Int,
    ): HarnessListResult {
        val total = harnessRepository.countByCreatorId(userId)
        val totalPages = if (size > 0) ((total + size - 1) / size).toInt() else 0
        if (total == 0L) return HarnessListResult(emptyList(), 0, 0)

        val items = harnessRepository.findByCreatorId(userId, page, size)
        val nickname = userInfoPort.getNickname(userId)
        return HarnessListResult(
            items = items.map { HarnessResult.from(it, nickname) },
            totalElements = total,
            totalPages = totalPages,
        )
    }

    @Transactional(readOnly = true)
    override fun getPublicHarnesses(
        page: Int,
        size: Int,
    ): HarnessListResult {
        val total = harnessRepository.countPublished()
        val totalPages = if (size > 0) ((total + size - 1) / size).toInt() else 0
        if (total == 0L) return HarnessListResult(emptyList(), 0, 0)

        val items = harnessRepository.findPublished(page, size)
        val creatorIds = items.map { it.creatorId }.toSet()
        val nicknames = userInfoPort.getNicknames(creatorIds)
        return HarnessListResult(
            items = items.map { HarnessResult.from(it, nicknames[it.creatorId]) },
            totalElements = total,
            totalPages = totalPages,
        )
    }

    private fun findAndCheckOwnership(
        harnessId: UUID,
        userId: UUID,
    ): Harness {
        val harness =
            harnessRepository.findById(HarnessId(harnessId))
                ?: throw BusinessException(LabErrorCode.HARNESS_NOT_FOUND)
        if (harness.creatorId != userId) {
            throw BusinessException(LabErrorCode.HARNESS_PERMISSION_DENIED)
        }
        return harness
    }

    private fun buildDetailResult(harness: Harness): HarnessDetailResult {
        val nickname = userInfoPort.getNickname(harness.creatorId)
        val skillIds = harness.skills.map { it.skillId }
        val skillTitles =
            if (skillIds.isNotEmpty()) {
                skillInfoPort.getSkillSummaries(skillIds).associate { it.id to it.title }
            } else {
                emptyMap()
            }
        return HarnessDetailResult.from(harness, nickname, skillTitles)
    }
}
