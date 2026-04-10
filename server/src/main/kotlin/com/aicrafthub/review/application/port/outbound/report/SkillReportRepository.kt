package com.aicrafthub.review.application.port.outbound.report

import com.aicrafthub.review.domain.model.report.SkillReport

/** 신고 저장소 Output Port */
interface SkillReportRepository {
    fun save(report: SkillReport): SkillReport
}
