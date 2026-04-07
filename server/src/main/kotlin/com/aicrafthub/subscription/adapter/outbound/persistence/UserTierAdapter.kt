package com.aicrafthub.subscription.adapter.outbound.persistence

import com.aicrafthub.subscription.application.port.outbound.UserTierPort
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Component
import java.util.UUID

/**
 * 사용자 티어 변경 Adapter (Anti-Corruption Layer).
 * auth 모듈 도메인에 의존하지 않고, users 테이블을 직접 UPDATE한다.
 */
@Component
class UserTierAdapter(
    private val jdbcTemplate: JdbcTemplate,
) : UserTierPort {
    override fun updateTier(
        userId: UUID,
        tier: String,
    ) {
        jdbcTemplate.update(
            "UPDATE users SET tier = ?, updated_at = NOW() WHERE id = ?",
            tier,
            userId,
        )
    }
}
