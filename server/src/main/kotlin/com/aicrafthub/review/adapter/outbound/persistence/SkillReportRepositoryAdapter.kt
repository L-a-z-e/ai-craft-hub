package com.aicrafthub.review.adapter.outbound.persistence

import com.aicrafthub.review.application.port.outbound.SkillReportRepository
import com.aicrafthub.review.domain.model.ReportId
import com.aicrafthub.review.domain.model.ReportReason
import com.aicrafthub.review.domain.model.ReportStatus
import com.aicrafthub.review.domain.model.SkillReport
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.stereotype.Repository
import java.util.UUID

interface SkillReportJpaRepository : JpaRepository<SkillReportJpaEntity, UUID>

@Repository
class SkillReportRepositoryAdapter(
    private val jpaRepository: SkillReportJpaRepository,
) : SkillReportRepository {
    override fun save(report: SkillReport): SkillReport {
        val entity =
            SkillReportJpaEntity(
                id = report.id.value,
                reporterId = report.reporterId,
                skillId = report.skillId,
                reason = report.reason.name,
                description = report.description,
                status = report.status.name,
                createdAt = report.createdAt,
                updatedAt = report.updatedAt,
            )
        val saved = jpaRepository.save(entity)
        return SkillReport(
            id = ReportId(saved.id),
            reporterId = saved.reporterId,
            skillId = saved.skillId,
            reason =
                runCatching {
                    ReportReason.valueOf(saved.reason)
                }.getOrElse { throw IllegalStateException("잘못된 신고 사유: ${saved.reason}") },
            description = saved.description,
            status =
                runCatching {
                    ReportStatus.valueOf(saved.status)
                }.getOrElse { throw IllegalStateException("잘못된 신고 상태: ${saved.status}") },
            createdAt = saved.createdAt,
            updatedAt = saved.updatedAt,
        )
    }
}
