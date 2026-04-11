package com.aicrafthub.subscription.application.port.inbound.creatorstats

import com.aicrafthub.subscription.application.dto.shared.DashboardSummary
import com.aicrafthub.subscription.application.dto.shared.RevenueTrendPoint
import com.aicrafthub.subscription.application.dto.shared.SkillPerformance
import java.util.UUID

interface GetCreatorAnalyticsUseCase {
    fun getDashboardSummary(userId: UUID): DashboardSummary

    fun getRevenueTrend(
        userId: UUID,
        days: Int,
    ): List<RevenueTrendPoint>

    fun getSkillPerformance(userId: UUID): List<SkillPerformance>
}
