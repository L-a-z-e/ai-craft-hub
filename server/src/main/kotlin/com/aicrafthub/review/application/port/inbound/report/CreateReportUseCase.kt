package com.aicrafthub.review.application.port.inbound.report

import com.aicrafthub.review.application.dto.report.CreateReportCommand
import com.aicrafthub.review.application.dto.report.ReportResult

/** 신고 생성 Input Port */
interface CreateReportUseCase {
    fun execute(command: CreateReportCommand): ReportResult
}
