package com.aicrafthub.payment.adapter.outbound.persistence

import com.aicrafthub.payment.application.port.outbound.SkillInfoPort
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Component
import java.math.BigDecimal
import java.util.UUID

/**
 * 스킬 정보 조회 Adapter (Anti-Corruption Layer).
 * craft 모듈 도메인에 의존하지 않고, skills 테이블을 직접 조회한다.
 */
@Component
class SkillInfoAdapter(
    private val jdbcTemplate: JdbcTemplate,
) : SkillInfoPort {
    override fun getSkillPrice(skillId: UUID): BigDecimal? =
        jdbcTemplate
            .query(
                "SELECT price FROM skills WHERE public_id = ? AND status = 'PUBLISHED'",
                { rs, _ -> rs.getBigDecimal("price") },
                skillId,
            ).firstOrNull()

    override fun getSkillAuthorId(skillId: UUID): UUID? =
        jdbcTemplate
            .query(
                """
                SELECT u.public_id FROM skills s
                JOIN users u ON u.id = s.author_id
                WHERE s.public_id = ? AND s.status = 'PUBLISHED'
                """.trimIndent(),
                { rs, _ -> rs.getObject("public_id", UUID::class.java) },
                skillId,
            ).firstOrNull()

    override fun getSkillTitle(skillId: UUID): String? =
        jdbcTemplate
            .query(
                "SELECT title FROM skills WHERE public_id = ? AND status = 'PUBLISHED'",
                { rs, _ -> rs.getString("title") },
                skillId,
            ).firstOrNull()

    override fun getSkillTitles(skillIds: Set<UUID>): Map<UUID, String> {
        if (skillIds.isEmpty()) return emptyMap()
        val placeholders = skillIds.joinToString(", ") { "?" }
        val sql = "SELECT public_id, title FROM skills WHERE public_id IN ($placeholders) AND status = 'PUBLISHED'"
        val result = mutableMapOf<UUID, String>()
        jdbcTemplate.query(sql, { rs, _ ->
            result[rs.getObject("public_id", UUID::class.java)] = rs.getString("title")
        }, *skillIds.toTypedArray())
        return result
    }
}
