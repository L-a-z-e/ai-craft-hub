package com.aicrafthub.review.application.service.report

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.review.application.dto.report.CreateReportCommand
import com.aicrafthub.review.application.dto.report.ReportResult
import com.aicrafthub.review.application.port.inbound.report.CreateReportUseCase
import com.aicrafthub.review.application.port.outbound.SkillOwnershipPort
import com.aicrafthub.review.application.port.outbound.report.SkillReportRepository
import com.aicrafthub.review.domain.model.report.ReportReason
import com.aicrafthub.review.domain.model.report.SkillReport
import com.aicrafthub.review.domain.model.shared.ReviewErrorCode
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

@Service
@Transactional
class ReportService(
    private val reportRepository: SkillReportRepository,
    private val skillOwnershipPort: SkillOwnershipPort,
) : CreateReportUseCase {
    override fun execute(command: CreateReportCommand): ReportResult {
        if (!skillOwnershipPort.isPublished(command.skillId)) {
            throw BusinessException(ReviewErrorCode.SKILL_NOT_PUBLISHED)
        }
        val reason =
            runCatching { ReportReason.valueOf(command.reason.uppercase()) }
                .getOrElse { throw BusinessException(ReviewErrorCode.INVALID_REPORT_REASON) }
        val report = SkillReport.create(command.reporterId, command.skillId, reason, command.description)
        val saved = reportRepository.save(report)
        return ReportResult.from(saved)
    }
}
