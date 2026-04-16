package com.aicrafthub.lab.adapter.outbound.persistence

import com.aicrafthub.lab.application.port.outbound.LabSkillInfoPort
import com.aicrafthub.lab.application.port.outbound.LabSkillSummary
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

/** ACL: skills 테이블 직접 쿼리 (모듈 경계 유지) */
@Repository
class LabSkillInfoAdapter(
    private val jdbcTemplate: JdbcTemplate,
) : LabSkillInfoPort {
    override fun existsPublished(skillId: UUID): Boolean {
        val count =
            jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM skills WHERE public_id = ? AND status = 'PUBLISHED'",
                Long::class.java,
                skillId,
            ) ?: 0L
        return count > 0
    }

    override fun getAuthorId(skillId: UUID): UUID? =
        jdbcTemplate
            .query(
                """
                SELECT u.public_id
                FROM skills s
                JOIN users u ON u.id = s.author_id
                WHERE s.public_id = ?
                """.trimIndent(),
                { rs, _ -> rs.getObject("public_id", UUID::class.java) },
                skillId,
            ).firstOrNull()

    override fun getSkillTitle(skillId: UUID): String? =
        jdbcTemplate
            .query(
                "SELECT title FROM skills WHERE public_id = ?",
                { rs, _ -> rs.getString("title") },
                skillId,
            ).firstOrNull()

    @Suppress("UNCHECKED_CAST")
    override fun getSkillSummaries(skillIds: List<UUID>): List<LabSkillSummary> {
        if (skillIds.isEmpty()) return emptyList()

        val placeholders = skillIds.joinToString(", ") { "?" }
        val sql =
            """
            SELECT s.public_id, s.title, s.description,
                   ARRAY_AGG(DISTINCT st.tag) FILTER (WHERE st.tag IS NOT NULL) AS tags,
                   (SELECT sc.content FROM skill_components sc WHERE sc.skill_id = s.id AND sc.type = 'PROMPT' LIMIT 1) AS content
            FROM skills s
            LEFT JOIN skill_tags st ON st.skill_id = s.id
            WHERE s.public_id IN ($placeholders) AND s.status = 'PUBLISHED'
            GROUP BY s.id, s.public_id, s.title, s.description
            """.trimIndent()

        return jdbcTemplate.query(sql, { rs, _ ->
            val tagsArray = rs.getArray("tags")
            val tags = (tagsArray?.array as? Array<String>)?.toList() ?: emptyList()
            LabSkillSummary(
                id = rs.getObject("public_id", UUID::class.java),
                title = rs.getString("title"),
                description = rs.getString("description"),
                tags = tags,
                content = rs.getString("content"),
            )
        }, *skillIds.toTypedArray())
    }
}
