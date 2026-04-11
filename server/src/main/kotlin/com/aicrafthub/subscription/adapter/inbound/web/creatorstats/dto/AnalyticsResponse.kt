package com.aicrafthub.subscription.adapter.inbound.web.creatorstats.dto

import com.aicrafthub.subscription.application.dto.shared.DashboardSummary
import com.aicrafthub.subscription.application.dto.shared.RevenueTrendPoint
import com.aicrafthub.subscription.application.dto.shared.SkillPerformance
import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "대시보드 요약")
data class DashboardSummaryResponse(
    @Schema(description = "총 수익")
    val totalRevenue: Long,
    @Schema(description = "총 판매 건수")
    val totalSales: Long,
    @Schema(description = "총 다운로드 수")
    val totalDownloads: Long,
    @Schema(description = "수익 변동률 (%)")
    val revenueChangePercent: Double,
    @Schema(description = "판매 변동률 (%)")
    val salesChangePercent: Double,
) {
    companion object {
        fun from(summary: DashboardSummary): DashboardSummaryResponse =
            DashboardSummaryResponse(
                totalRevenue = summary.totalRevenue.toLong(),
                totalSales = summary.totalSales,
                totalDownloads = summary.totalDownloads,
                revenueChangePercent = summary.revenueChangePercent,
                salesChangePercent = summary.salesChangePercent,
            )
    }
}

@Schema(description = "수익 추이 데이터 포인트")
data class RevenueTrendResponse(
    @Schema(description = "날짜")
    val date: String,
    @Schema(description = "수익")
    val revenue: Long,
    @Schema(description = "판매 건수")
    val sales: Long,
) {
    companion object {
        fun from(point: RevenueTrendPoint): RevenueTrendResponse =
            RevenueTrendResponse(
                date = point.date.toString(),
                revenue = point.revenue.toLong(),
                sales = point.sales,
            )
    }
}

@Schema(description = "스킬 성과")
data class SkillPerformanceResponse(
    @Schema(description = "스킬 ID")
    val skillId: String,
    @Schema(description = "스킬 제목")
    val title: String,
    @Schema(description = "조회수")
    val views: Long,
    @Schema(description = "구매 수")
    val purchases: Long,
    @Schema(description = "전환율 (%)")
    val conversionRate: Double,
    @Schema(description = "평균 평점")
    val avgRating: Double,
    @Schema(description = "다운로드 수")
    val downloadCount: Long,
) {
    companion object {
        fun from(perf: SkillPerformance): SkillPerformanceResponse =
            SkillPerformanceResponse(
                skillId = perf.skillId,
                title = perf.title,
                views = perf.views,
                purchases = perf.purchases,
                conversionRate = perf.conversionRate,
                avgRating = perf.avgRating,
                downloadCount = perf.downloadCount,
            )
    }
}
