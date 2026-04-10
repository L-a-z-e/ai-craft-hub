package com.aicrafthub.review.domain.model.usage

import java.time.Instant
import java.util.UUID

/** 스킬 사용 이력 (VIEW/DOWNLOAD/FORK) */
data class SkillUsageLog(
    val id: Long = 0L,
    val skillId: UUID,
    val userId: UUID?,
    val action: UsageAction,
    val ipAddress: String? = null,
    val createdAt: Instant = Instant.now(),
)
