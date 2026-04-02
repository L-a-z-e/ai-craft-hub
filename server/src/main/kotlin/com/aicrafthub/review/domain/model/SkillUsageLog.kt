package com.aicrafthub.review.domain.model

import java.time.Instant
import java.util.UUID

/** 스킬 사용 이력 (VIEW/DOWNLOAD/FORK) */
data class SkillUsageLog(
    val id: UUID = UUID.randomUUID(),
    val skillId: UUID,
    val userId: UUID?,
    val action: UsageAction,
    val createdAt: Instant = Instant.now(),
)
