package com.aicrafthub.review.application.service

import com.aicrafthub.review.application.port.inbound.RecordUsageUseCase
import com.aicrafthub.review.application.port.outbound.SkillUsageLogRepository
import com.aicrafthub.review.domain.model.SkillUsageLog
import com.aicrafthub.review.domain.model.UsageAction
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class UsageTrackingService(
    private val usageLogRepository: SkillUsageLogRepository,
) : RecordUsageUseCase {
    override fun record(
        skillId: UUID,
        userId: UUID?,
        action: String,
    ) {
        val usageAction =
            runCatching { UsageAction.valueOf(action.uppercase()) }
                .getOrElse { return }
        val log = SkillUsageLog(skillId = skillId, userId = userId, action = usageAction)
        usageLogRepository.save(log)
    }
}
