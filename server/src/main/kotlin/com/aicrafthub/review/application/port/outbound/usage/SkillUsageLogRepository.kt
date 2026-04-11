package com.aicrafthub.review.application.port.outbound.usage

import com.aicrafthub.review.domain.model.usage.SkillUsageLog

/** 사용 이력 저장소 Output Port */
interface SkillUsageLogRepository {
    fun save(log: SkillUsageLog): SkillUsageLog
}
