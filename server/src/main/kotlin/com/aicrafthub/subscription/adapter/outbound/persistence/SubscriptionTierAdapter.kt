package com.aicrafthub.subscription.adapter.outbound.persistence

import com.aicrafthub.common.application.port.SubscriptionTierPort
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Component
import java.util.UUID

/**
 * 구독 기반 티어 조회 Adapter (Anti-Corruption Layer).
 * auth 모듈의 SubscriptionTierPort를 구현하여 역방향 의존성을 방지한다.
 * subscriptions 테이블의 ACTIVE 상태를 확인하여 PRO/FREE 문자열을 반환한다.
 */
@Component
class SubscriptionTierAdapter(
    private val jdbcTemplate: JdbcTemplate,
) : SubscriptionTierPort {
    override fun getTierName(userId: UUID): String {
        val hasActive =
            jdbcTemplate.queryForObject(
                """
                SELECT EXISTS (
                    SELECT 1 FROM subscriptions s
                    JOIN users u ON u.id = s.user_id
                    WHERE u.public_id = ? AND s.status = 'ACTIVE'
                )
                """.trimIndent(),
                Boolean::class.java,
                userId,
            ) ?: false
        return if (hasActive) "PRO" else "FREE"
    }
}
