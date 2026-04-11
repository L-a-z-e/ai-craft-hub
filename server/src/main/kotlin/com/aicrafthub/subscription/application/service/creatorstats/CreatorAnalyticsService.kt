package com.aicrafthub.subscription.application.service.creatorstats

import com.aicrafthub.subscription.application.dto.shared.DashboardSummary
import com.aicrafthub.subscription.application.dto.shared.RevenueTrendPoint
import com.aicrafthub.subscription.application.dto.shared.SkillPerformance
import com.aicrafthub.subscription.application.port.inbound.creatorstats.GetCreatorAnalyticsUseCase
import com.aicrafthub.subscription.application.port.outbound.creatorstats.CreatorStatsPort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional(readOnly = true)
class CreatorAnalyticsService(
    private val creatorStatsPort: CreatorStatsPort,
) : GetCreatorAnalyticsUseCase {
    override fun getDashboardSummary(userId: UUID): DashboardSummary = creatorStatsPort.getDashboardSummary(userId)

    override fun getRevenueTrend(
        userId: UUID,
        days: Int,
    ): List<RevenueTrendPoint> = creatorStatsPort.getRevenueTrend(userId, days)

    override fun getSkillPerformance(userId: UUID): List<SkillPerformance> =
        creatorStatsPort.getSkillPerformance(userId)
}
