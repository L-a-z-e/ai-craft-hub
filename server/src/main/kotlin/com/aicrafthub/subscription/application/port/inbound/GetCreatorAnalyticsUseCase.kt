package com.aicrafthub.subscription.application.port.inbound

import com.aicrafthub.subscription.application.dto.DashboardSummary
import com.aicrafthub.subscription.application.dto.RevenueTrendPoint
import com.aicrafthub.subscription.application.dto.SkillPerformance
import java.util.UUID

interface GetCreatorAnalyticsUseCase {
    fun getDashboardSummary(userId: UUID): DashboardSummary

    fun getRevenueTrend(
        userId: UUID,
        days: Int,
    ): List<RevenueTrendPoint>

    fun getSkillPerformance(userId: UUID): List<SkillPerformance>
}
