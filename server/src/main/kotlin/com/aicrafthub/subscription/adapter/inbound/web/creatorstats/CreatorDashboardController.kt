package com.aicrafthub.subscription.adapter.inbound.web.creatorstats

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.subscription.adapter.inbound.web.creatorstats.dto.DashboardSummaryResponse
import com.aicrafthub.subscription.adapter.inbound.web.creatorstats.dto.RevenueTrendResponse
import com.aicrafthub.subscription.adapter.inbound.web.creatorstats.dto.SkillPerformanceResponse
import com.aicrafthub.subscription.application.port.inbound.creatorstats.GetCreatorAnalyticsUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.validation.annotation.Validated
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "Creator Dashboard", description = "창작자 대시보드 API")
@RestController
@Validated
@RequestMapping("/api/v1/dashboard")
@SecurityRequirement(name = "bearerAuth")
class CreatorDashboardController(
    private val getCreatorAnalyticsUseCase: GetCreatorAnalyticsUseCase,
) {
    @Operation(summary = "대시보드 요약", description = "총 수익, 판매 건수, 다운로드 수를 조회한다")
    @GetMapping("/summary")
    fun getSummary(
        @AuthenticationPrincipal userId: UUID,
    ): ApiResponse<DashboardSummaryResponse> {
        val summary = getCreatorAnalyticsUseCase.getDashboardSummary(userId)
        return ApiResponse.success(DashboardSummaryResponse.from(summary))
    }

    @Operation(summary = "수익 추이", description = "일별 수익/판매 추이를 조회한다")
    @GetMapping("/revenue")
    fun getRevenueTrend(
        @AuthenticationPrincipal userId: UUID,
        @RequestParam(defaultValue = "30") @Min(1) @Max(365) days: Int,
    ): ApiResponse<List<RevenueTrendResponse>> {
        val trend = getCreatorAnalyticsUseCase.getRevenueTrend(userId, days)
        return ApiResponse.success(trend.map { RevenueTrendResponse.from(it) })
    }

    @Operation(summary = "스킬 성과", description = "PUBLISHED 스킬의 조회/구매/전환율/평점을 조회한다")
    @GetMapping("/skills/performance")
    fun getSkillPerformance(
        @AuthenticationPrincipal userId: UUID,
    ): ApiResponse<List<SkillPerformanceResponse>> {
        val performance = getCreatorAnalyticsUseCase.getSkillPerformance(userId)
        return ApiResponse.success(performance.map { SkillPerformanceResponse.from(it) })
    }
}
