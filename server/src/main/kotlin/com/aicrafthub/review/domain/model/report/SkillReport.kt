package com.aicrafthub.review.domain.model.report

import com.aicrafthub.common.domain.model.BaseEntity
import java.time.Instant
import java.util.UUID

/**
 * 스킬 신고.
 */
class SkillReport(
    id: ReportId,
    val internalId: Long = 0L,
    val reporterId: UUID,
    val skillId: UUID,
    val reason: ReportReason,
    val description: String?,
    val status: ReportStatus = ReportStatus.PENDING,
    createdAt: Instant = Instant.now(),
    updatedAt: Instant = Instant.now(),
) : BaseEntity<ReportId>(id, createdAt, updatedAt) {
    companion object {
        fun create(
            reporterId: UUID,
            skillId: UUID,
            reason: ReportReason,
            description: String?,
        ): SkillReport =
            SkillReport(
                id = ReportId.generate(),
                reporterId = reporterId,
                skillId = skillId,
                reason = reason,
                description = description,
            )
    }
}
