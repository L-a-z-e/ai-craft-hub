package com.aicrafthub.subscription.application.service

import com.aicrafthub.subscription.application.dto.shared.DashboardSummary
import com.aicrafthub.subscription.application.dto.shared.RevenueTrendPoint
import com.aicrafthub.subscription.application.dto.shared.SkillPerformance
import com.aicrafthub.subscription.application.port.outbound.creatorstats.CreatorStatsPort
import com.aicrafthub.subscription.application.service.creatorstats.CreatorAnalyticsService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.LocalDate
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("CreatorAnalyticsService")
class CreatorAnalyticsServiceTest {
    private val creatorStatsPort = mockk<CreatorStatsPort>()
    private lateinit var service: CreatorAnalyticsService

    @BeforeEach
    fun setUp() {
        service = CreatorAnalyticsService(creatorStatsPort)
    }

    @Nested
    @DisplayName("대시보드 요약 — getDashboardSummary")
    inner class GetDashboardSummary {
        @Test
        fun `should_returnSummary_when_called`() {
            val userId = UUID.randomUUID()
            val expected =
                DashboardSummary(
                    totalRevenue = BigDecimal("150000"),
                    totalSales = 15L,
                    totalDownloads = 30L,
                    revenueChangePercent = 12.5,
                    salesChangePercent = 8.3,
                )

            every { creatorStatsPort.getDashboardSummary(userId) } returns expected

            val result = service.getDashboardSummary(userId)

            assertEquals(expected.totalRevenue, result.totalRevenue)
            assertEquals(expected.totalSales, result.totalSales)
            assertEquals(expected.totalDownloads, result.totalDownloads)
            assertEquals(expected.revenueChangePercent, result.revenueChangePercent)
            verify { creatorStatsPort.getDashboardSummary(userId) }
        }

        @Test
        fun `should_returnZeroSummary_when_noData`() {
            val userId = UUID.randomUUID()
            val empty =
                DashboardSummary(
                    totalRevenue = BigDecimal.ZERO,
                    totalSales = 0L,
                    totalDownloads = 0L,
                    revenueChangePercent = 0.0,
                    salesChangePercent = 0.0,
                )

            every { creatorStatsPort.getDashboardSummary(userId) } returns empty

            val result = service.getDashboardSummary(userId)

            assertEquals(BigDecimal.ZERO, result.totalRevenue)
            assertEquals(0L, result.totalSales)
        }
    }

    @Nested
    @DisplayName("수익 추이 — getRevenueTrend")
    inner class GetRevenueTrend {
        @Test
        fun `should_returnTrendPoints_when_called`() {
            val userId = UUID.randomUUID()
            val days = 30
            val today = LocalDate.now()
            val points =
                listOf(
                    RevenueTrendPoint(date = today.minusDays(1), revenue = BigDecimal("9900"), sales = 1L),
                    RevenueTrendPoint(date = today, revenue = BigDecimal("19800"), sales = 2L),
                )

            every { creatorStatsPort.getRevenueTrend(userId, days) } returns points

            val result = service.getRevenueTrend(userId, days)

            assertEquals(2, result.size)
            assertEquals(BigDecimal("9900"), result[0].revenue)
            assertEquals(2L, result[1].sales)
            verify { creatorStatsPort.getRevenueTrend(userId, days) }
        }

        @Test
        fun `should_returnEmpty_when_noTrendData`() {
            val userId = UUID.randomUUID()
            val days = 7

            every { creatorStatsPort.getRevenueTrend(userId, days) } returns emptyList()

            val result = service.getRevenueTrend(userId, days)

            assertTrue(result.isEmpty())
        }
    }

    @Nested
    @DisplayName("스킬 성과 — getSkillPerformance")
    inner class GetSkillPerformance {
        @Test
        fun `should_returnPerformance_when_called`() {
            val userId = UUID.randomUUID()
            val skillId = UUID.randomUUID().toString()
            val performances =
                listOf(
                    SkillPerformance(
                        skillId = skillId,
                        title = "AI 코드 리뷰 스킬",
                        views = 500L,
                        purchases = 50L,
                        conversionRate = 10.0,
                        avgRating = 4.5,
                        downloadCount = 120L,
                    ),
                )

            every { creatorStatsPort.getSkillPerformance(userId) } returns performances

            val result = service.getSkillPerformance(userId)

            assertEquals(1, result.size)
            assertEquals(skillId, result[0].skillId)
            assertEquals(500L, result[0].views)
            assertEquals(10.0, result[0].conversionRate)
            verify { creatorStatsPort.getSkillPerformance(userId) }
        }

        @Test
        fun `should_returnEmpty_when_noPublishedSkills`() {
            val userId = UUID.randomUUID()

            every { creatorStatsPort.getSkillPerformance(userId) } returns emptyList()

            val result = service.getSkillPerformance(userId)

            assertTrue(result.isEmpty())
        }
    }
}
