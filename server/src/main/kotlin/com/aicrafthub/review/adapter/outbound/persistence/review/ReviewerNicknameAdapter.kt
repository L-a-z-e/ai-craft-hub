package com.aicrafthub.review.adapter.outbound.persistence.review

import com.aicrafthub.review.application.port.outbound.review.ReviewerNicknamePort
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

/** users 테이블에서 닉네임 조회 (auth 모듈 도메인 참조 없음) */
@Repository
class ReviewerNicknameAdapter(
    private val jdbcTemplate: JdbcTemplate,
) : ReviewerNicknamePort {
    override fun getNickname(userId: UUID): String? =
        jdbcTemplate
            .query(
                "SELECT nickname FROM users WHERE id = ?",
                { rs, _ -> rs.getString("nickname") },
                userId,
            ).firstOrNull()

    override fun getNicknames(userIds: List<UUID>): Map<UUID, String> {
        if (userIds.isEmpty()) return emptyMap()
        val placeholders = userIds.joinToString(", ") { "?" }
        return jdbcTemplate
            .query(
                "SELECT id, nickname FROM users WHERE id IN ($placeholders)",
                { rs, _ -> rs.getObject("id", UUID::class.java) to rs.getString("nickname") },
                *userIds.toTypedArray(),
            ).toMap()
    }
}
