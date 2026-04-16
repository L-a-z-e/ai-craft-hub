package com.aicrafthub.review.adapter.outbound.persistence

import com.aicrafthub.review.application.port.outbound.SkillOwnershipPort
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

/** skills 테이블 직접 쿼리 (craft 모듈 도메인 참조 없음) */
@Repository
class SkillOwnershipAdapter(
    private val jdbcTemplate: JdbcTemplate,
) : SkillOwnershipPort {
    override fun getSkillAuthorId(skillId: UUID): UUID? =
        jdbcTemplate
            .query(
                "SELECT u.public_id FROM skills s JOIN users u ON u.id = s.author_id WHERE s.public_id = ?",
                { rs, _ -> rs.getObject("public_id", UUID::class.java) },
                skillId,
            ).firstOrNull()

    override fun isPublished(skillId: UUID): Boolean =
        jdbcTemplate
            .query(
                "SELECT 1 FROM skills WHERE public_id = ? AND status = 'PUBLISHED'",
                { _, _ -> true },
                skillId,
            ).isNotEmpty()

    override fun getSkillTitle(skillId: UUID): String? =
        jdbcTemplate
            .query(
                "SELECT title FROM skills WHERE public_id = ?",
                { rs, _ -> rs.getString("title") },
                skillId,
            ).firstOrNull()
}
