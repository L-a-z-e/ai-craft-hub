package com.aicrafthub.subscription.application.port.outbound.creatorstats

import com.aicrafthub.subscription.application.dto.shared.DashboardSummary
import com.aicrafthub.subscription.application.dto.shared.RevenueTrendPoint
import com.aicrafthub.subscription.application.dto.shared.SkillPerformance
import java.util.UUID

/**
 * 창작자 통계 조회 포트 (Anti-Corruption Layer).
 * 여러 모듈의 테이블을 직접 조회하여 통계를 집계한다.
 */
interface CreatorStatsPort {
    fun getDashboardSummary(
        userId: UUID,
        currentDays: Int = 30,
    ): DashboardSummary

    fun getRevenueTrend(
        userId: UUID,
        days: Int,
    ): List<RevenueTrendPoint>

    fun getSkillPerformance(userId: UUID): List<SkillPerformance>
}
