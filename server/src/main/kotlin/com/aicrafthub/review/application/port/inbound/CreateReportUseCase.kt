package com.aicrafthub.review.application.port.inbound

import com.aicrafthub.review.application.dto.CreateReportCommand
import com.aicrafthub.review.application.dto.ReportResult

/** 신고 생성 Input Port */
interface CreateReportUseCase {
    fun execute(command: CreateReportCommand): ReportResult
}
