package com.aicrafthub.review.application.service.usage

import com.aicrafthub.review.application.port.inbound.usage.RecordUsageUseCase
import com.aicrafthub.review.application.port.outbound.usage.SkillUsageLogRepository
import com.aicrafthub.review.domain.model.usage.SkillUsageLog
import com.aicrafthub.review.domain.model.usage.UsageAction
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
