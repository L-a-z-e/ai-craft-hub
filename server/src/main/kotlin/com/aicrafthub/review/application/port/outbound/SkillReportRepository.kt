package com.aicrafthub.review.application.port.outbound

import com.aicrafthub.review.domain.model.SkillReport

/** 신고 저장소 Output Port */
interface SkillReportRepository {
    fun save(report: SkillReport): SkillReport
}
