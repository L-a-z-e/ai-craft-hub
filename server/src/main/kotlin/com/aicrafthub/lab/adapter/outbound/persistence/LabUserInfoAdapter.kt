package com.aicrafthub.lab.adapter.outbound.persistence

import com.aicrafthub.lab.application.port.outbound.LabUserInfoPort
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

/** ACL: users 테이블 직접 쿼리 (모듈 경계 유지) */
@Repository
class LabUserInfoAdapter(
    private val jdbcTemplate: JdbcTemplate,
) : LabUserInfoPort {
    override fun existsById(userId: UUID): Boolean {
        val count =
            jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM users WHERE id = ?",
                Long::class.java,
                userId,
            ) ?: 0L
        return count > 0
    }

    override fun getNickname(userId: UUID): String? =
        jdbcTemplate
            .query(
                "SELECT nickname FROM users WHERE id = ?",
                { rs, _ -> rs.getString("nickname") },
                userId,
            ).firstOrNull()

    override fun getNicknames(userIds: Set<UUID>): Map<UUID, String?> {
        if (userIds.isEmpty()) return emptyMap()
        val placeholders = userIds.joinToString(", ") { "?" }
        val sql = "SELECT id, nickname FROM users WHERE id IN ($placeholders)"
        val result = mutableMapOf<UUID, String?>()
        jdbcTemplate.query(sql, { rs, _ ->
            result[rs.getObject("id", UUID::class.java)] = rs.getString("nickname")
        }, *userIds.toTypedArray())
        return result
    }
}
