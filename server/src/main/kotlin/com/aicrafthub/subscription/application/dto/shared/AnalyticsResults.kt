package com.aicrafthub.subscription.application.dto.shared

import java.math.BigDecimal
import java.time.LocalDate

data class DashboardSummary(
    val totalRevenue: BigDecimal,
    val totalSales: Long,
    val totalDownloads: Long,
    val revenueChangePercent: Double,
    val salesChangePercent: Double,
)

data class SkillPerformance(
    val skillId: String,
    val title: String,
    val views: Long,
    val purchases: Long,
    val conversionRate: Double,
    val avgRating: Double,
    val downloadCount: Long,
)

data class RevenueTrendPoint(
    val date: LocalDate,
    val revenue: BigDecimal,
    val sales: Long,
)
