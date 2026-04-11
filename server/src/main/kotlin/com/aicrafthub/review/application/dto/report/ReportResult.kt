package com.aicrafthub.review.application.dto.report

import com.aicrafthub.review.domain.model.report.SkillReport
import java.time.Instant
import java.util.UUID

data class ReportResult(
    val id: UUID,
    val skillId: UUID,
    val reason: String,
    val status: String,
    val createdAt: Instant,
) {
    companion object {
        fun from(report: SkillReport): ReportResult =
            ReportResult(
                id = report.id.value,
                skillId = report.skillId,
                reason = report.reason.name,
                status = report.status.name,
                createdAt = report.createdAt,
            )
    }
}
