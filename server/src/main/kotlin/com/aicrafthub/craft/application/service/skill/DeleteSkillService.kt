package com.aicrafthub.craft.application.service.skill

import com.aicrafthub.craft.application.port.inbound.skill.DeleteSkillUseCase
import com.aicrafthub.craft.application.port.outbound.component.SkillComponentRepository
import com.aicrafthub.craft.application.port.outbound.skill.SkillRepository
import com.aicrafthub.craft.domain.exception.InvalidSkillStateException
import com.aicrafthub.craft.domain.exception.SkillNotFoundException
import com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillStatus
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * 스킬 삭제 서비스. DRAFT 상태만 삭제 가능.
 * 컴포넌트를 먼저 삭제한 후 스킬을 삭제한다.
 */
@Service
@Transactional
class DeleteSkillService(
    private val skillRepository: SkillRepository,
    private val skillComponentRepository: SkillComponentRepository,
) : DeleteSkillUseCase {
    override fun delete(
        skillId: UUID,
        authorId: UUID,
    ) {
        val id = SkillId(skillId)
        val skill = skillRepository.findById(id) ?: throw SkillNotFoundException(skillId.toString())

        if (skill.authorId != authorId) {
            throw SkillPermissionDeniedException(skillId.toString())
        }

        // PUBLISHED/ARCHIVED 상태는 삭제 불가 — 409 Conflict
        if (skill.status != SkillStatus.DRAFT) {
            throw InvalidSkillStateException(skill.status, SkillStatus.DRAFT)
        }

        skillComponentRepository.deleteBySkillId(id)
        skillRepository.delete(id)
    }
}
