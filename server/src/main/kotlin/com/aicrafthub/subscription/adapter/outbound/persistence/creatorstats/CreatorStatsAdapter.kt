package com.aicrafthub.subscription.adapter.outbound.persistence.creatorstats

import com.aicrafthub.subscription.application.dto.shared.DashboardSummary
import com.aicrafthub.subscription.application.dto.shared.RevenueTrendPoint
import com.aicrafthub.subscription.application.dto.shared.SkillPerformance
import com.aicrafthub.subscription.application.port.outbound.creatorstats.CreatorStatsPort
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.util.UUID

/**
 * 창작자 통계 Adapter (Anti-Corruption Layer).
 * skill_usage_logs, orders, settlements, skills 테이블을 직접 조회한다.
 *
 * V35: settlements.seller_id, skills.author_id, skill_usage_logs.user_id → BIGINT 전환
 * V40: transactions → orders 리네임
 * → UUID(public_id) 파라미터를 내부 BIGINT id로 변환 후 쿼리 바인딩
 */
@Component
class CreatorStatsAdapter(
    private val jdbcTemplate: JdbcTemplate,
) : CreatorStatsPort {
    override fun getDashboardSummary(
        userId: UUID,
        currentDays: Int,
    ): DashboardSummary {
        val internalId =
            resolveUserInternalId(userId) ?: return DashboardSummary(
                totalRevenue = BigDecimal.ZERO,
                totalSales = 0L,
                totalDownloads = 0L,
                revenueChangePercent = 0.0,
                salesChangePercent = 0.0,
            )

        // 현재 기간 수익
        val currentRevenue =
            jdbcTemplate.queryForObject(
                """
                SELECT COALESCE(SUM(net_amount), 0) FROM settlements
                WHERE seller_id = ? AND created_at >= NOW() - MAKE_INTERVAL(days => ?)
                """.trimIndent(),
                BigDecimal::class.java,
                internalId,
                currentDays,
            ) ?: BigDecimal.ZERO

        // 이전 기간 수익 (비교용)
        val previousRevenue =
            jdbcTemplate.queryForObject(
                """
                SELECT COALESCE(SUM(net_amount), 0) FROM settlements
                WHERE seller_id = ? AND created_at >= NOW() - MAKE_INTERVAL(days => ?)
                AND created_at < NOW() - MAKE_INTERVAL(days => ?)
                """.trimIndent(),
                BigDecimal::class.java,
                internalId,
                currentDays * 2,
                currentDays,
            ) ?: BigDecimal.ZERO

        // 현재 기간 판매 건수
        val currentSales =
            jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*) FROM orders o
                JOIN skills s ON o.skill_id = s.id
                WHERE s.author_id = ? AND o.status = 'CONFIRMED'
                AND o.created_at >= NOW() - MAKE_INTERVAL(days => ?)
                """.trimIndent(),
                Long::class.java,
                internalId,
                currentDays,
            ) ?: 0L

        // 이전 기간 판매 건수
        val previousSales =
            jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*) FROM orders o
                JOIN skills s ON o.skill_id = s.id
                WHERE s.author_id = ? AND o.status = 'CONFIRMED'
                AND o.created_at >= NOW() - MAKE_INTERVAL(days => ?)
                AND o.created_at < NOW() - MAKE_INTERVAL(days => ?)
                """.trimIndent(),
                Long::class.java,
                internalId,
                currentDays * 2,
                currentDays,
            ) ?: 0L

        // 총 다운로드
        val totalDownloads =
            jdbcTemplate.queryForObject(
                """
                SELECT COUNT(*) FROM skill_usage_logs ul
                JOIN skills s ON ul.skill_id = s.id
                WHERE s.author_id = ? AND ul.action = 'DOWNLOAD'
                """.trimIndent(),
                Long::class.java,
                internalId,
            ) ?: 0L

        val revenueChange = calculateChangePercent(previousRevenue.toDouble(), currentRevenue.toDouble())
        val salesChange = calculateChangePercent(previousSales.toDouble(), currentSales.toDouble())

        return DashboardSummary(
            totalRevenue = currentRevenue,
            totalSales = currentSales,
            totalDownloads = totalDownloads,
            revenueChangePercent = revenueChange,
            salesChangePercent = salesChange,
        )
    }

    override fun getRevenueTrend(
        userId: UUID,
        days: Int,
    ): List<RevenueTrendPoint> {
        val internalId = resolveUserInternalId(userId) ?: return emptyList()
        return jdbcTemplate.query(
            """
            SELECT DATE(st.created_at) as sale_date,
                   COALESCE(SUM(st.net_amount), 0) as revenue,
                   COUNT(*) as sales
            FROM settlements st
            WHERE st.seller_id = ? AND st.created_at >= NOW() - MAKE_INTERVAL(days => ?)
            GROUP BY DATE(st.created_at)
            ORDER BY sale_date
            """.trimIndent(),
            { rs, _ ->
                RevenueTrendPoint(
                    date = rs.getDate("sale_date").toLocalDate(),
                    revenue = rs.getBigDecimal("revenue"),
                    sales = rs.getLong("sales"),
                )
            },
            internalId,
            days,
        )
    }

    override fun getSkillPerformance(userId: UUID): List<SkillPerformance> {
        val internalId = resolveUserInternalId(userId) ?: return emptyList()
        return jdbcTemplate.query(
            """
            SELECT s.public_id, s.title,
                   COALESCE(ss.avg_rating, 0.0) AS avg_rating,
                   COALESCE(ss.download_count, 0) AS download_count,
                   COALESCE(view_counts.cnt, 0) AS views,
                   COALESCE(purchase_counts.cnt, 0) AS purchases
            FROM skills s
            LEFT JOIN skill_stats ss ON s.id = ss.skill_id
            LEFT JOIN (
                SELECT skill_id, COUNT(*) as cnt FROM skill_usage_logs WHERE action = 'VIEW' GROUP BY skill_id
            ) view_counts ON s.id = view_counts.skill_id
            LEFT JOIN (
                SELECT skill_id, COUNT(*) as cnt FROM orders WHERE status = 'CONFIRMED' GROUP BY skill_id
            ) purchase_counts ON s.id = purchase_counts.skill_id
            WHERE s.author_id = ? AND s.status = 'PUBLISHED'
            ORDER BY purchases DESC, views DESC
            """.trimIndent(),
            { rs, _ ->
                val views = rs.getLong("views")
                val purchases = rs.getLong("purchases")
                SkillPerformance(
                    skillId = rs.getObject("public_id", UUID::class.java).toString(),
                    title = rs.getString("title"),
                    views = views,
                    purchases = purchases,
                    conversionRate = if (views > 0) purchases.toDouble() / views * 100 else 0.0,
                    avgRating = rs.getDouble("avg_rating"),
                    downloadCount = rs.getLong("download_count"),
                )
            },
            internalId,
        )
    }

    /**
     * users.public_id(UUID) → users.id(BIGINT) 조회.
     * V35에서 settlements.seller_id, skills.author_id 등 FK가 BIGINT로 전환됨.
     */
    private fun resolveUserInternalId(userPublicId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM users WHERE public_id = ? LIMIT 1",
                { rs, _ -> rs.getLong("id") },
                userPublicId,
            ).firstOrNull()

    private fun calculateChangePercent(
        previous: Double,
        current: Double,
    ): Double =
        if (previous == 0.0) {
            if (current > 0) 100.0 else 0.0
        } else {
            ((current - previous) / previous * 100)
        }
}
