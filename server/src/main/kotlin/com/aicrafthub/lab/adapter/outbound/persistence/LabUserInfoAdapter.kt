package com.aicrafthub.lab.adapter.outbound.persistence

import com.aicrafthub.lab.application.port.outbound.LabUserInfoPort
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

/** ACL: users/user_profiles 테이블 직접 쿼리 (모듈 경계 유지) */
@Repository
class LabUserInfoAdapter(
    private val jdbcTemplate: JdbcTemplate,
) : LabUserInfoPort {
    override fun existsById(userId: UUID): Boolean {
        val count =
            jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE public_id = ?",
                Long::class.java,
                userId,
            ) ?: 0L
        return count > 0
    }

    override fun getNickname(userId: UUID): String? =
        jdbcTemplate
            .query(
                """
                SELECT up.nickname
                FROM user_profiles up
                JOIN users u ON u.id = up.user_id
                WHERE u.public_id = ?
                """.trimIndent(),
                { rs, _ -> rs.getString("nickname") },
                userId,
            ).firstOrNull()

    override fun getNicknames(userIds: Set<UUID>): Map<UUID, String?> {
        if (userIds.isEmpty()) return emptyMap()
        val placeholders = userIds.joinToString(", ") { "?" }
        val sql =
            """
            SELECT u.public_id, up.nickname
            FROM user_profiles up
            JOIN users u ON u.id = up.user_id
            WHERE u.public_id IN ($placeholders)
            """.trimIndent()
        val result = mutableMapOf<UUID, String?>()
        jdbcTemplate.query(sql, { rs, _ ->
            result[rs.getObject("public_id", UUID::class.java)] = rs.getString("nickname")
        }, *userIds.toTypedArray())
        return result
    }
}
