package com.aicrafthub.craft.adapter.outbound.persistence.skill

import org.springframework.jdbc.core.BatchPreparedStatementSetter
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.PreparedStatement

/**
 * skill_tags 조인 테이블 관리. JdbcTemplate 사용.
 * JPA 엔티티로 매핑하지 않고 직접 SQL로 처리한다.
 * skill_id는 skills.id(Long BIGSERIAL) FK를 사용한다.
 */
@Repository
class SkillTagJdbcRepository(
    private val jdbcTemplate: JdbcTemplate,
) {
    /**
     * 스킬의 태그 목록을 조회한다.
     */
    fun findTagsBySkillId(skillId: Long): List<String> =
        jdbcTemplate.query(
            "SELECT tag FROM skill_tags WHERE skill_id = ? ORDER BY tag",
            { rs, _ -> rs.getString("tag") },
            skillId,
        )

    /**
     * 여러 스킬의 태그를 일괄 조회한다. N+1 방지용 IN 쿼리.
     * @return skill 내부 id → 태그 목록 Map. 태그 없는 skill은 Map에 없음
     */
    fun findTagsBySkillIds(skillIds: Set<Long>): Map<Long, List<String>> {
        if (skillIds.isEmpty()) return emptyMap()
        val placeholders = skillIds.joinToString(", ") { "?" }
        val sql = "SELECT skill_id, tag FROM skill_tags WHERE skill_id IN ($placeholders) ORDER BY skill_id, tag"
        val result = mutableMapOf<Long, MutableList<String>>()
        jdbcTemplate.query(sql, { rs, _ ->
            val id = rs.getLong("skill_id")
            result.getOrPut(id) { mutableListOf() }.add(rs.getString("tag"))
        }, *skillIds.toTypedArray())
        return result
    }

    /**
     * 스킬의 태그를 저장한다. 기존 태그를 모두 삭제 후 새로 삽입한다.
     */
    fun saveTags(
        skillId: Long,
        tags: List<String>,
    ) {
        deleteBySkillId(skillId)
        if (tags.isEmpty()) return

        jdbcTemplate.batchUpdate(
            "INSERT INTO skill_tags (skill_id, tag) VALUES (?, ?)",
            object : BatchPreparedStatementSetter {
                override fun setValues(
                    ps: PreparedStatement,
                    i: Int,
                ) {
                    ps.setLong(1, skillId)
                    ps.setString(2, tags[i])
                }

                override fun getBatchSize(): Int = tags.size
            },
        )
    }

    /**
     * 스킬의 모든 태그를 삭제한다.
     */
    fun deleteBySkillId(skillId: Long) {
        jdbcTemplate.update("DELETE FROM skill_tags WHERE skill_id = ?", skillId)
    }
}
