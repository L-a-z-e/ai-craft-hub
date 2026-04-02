package com.aicrafthub.craft.adapter.outbound.persistence

import org.springframework.jdbc.core.BatchPreparedStatementSetter
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.PreparedStatement
import java.util.UUID

/**
 * skill_tags 조인 테이블 관리. JdbcTemplate 사용.
 * JPA 엔티티로 매핑하지 않고 직접 SQL로 처리한다.
 */
@Repository
class SkillTagJdbcRepository(
    private val jdbcTemplate: JdbcTemplate,
) {
    /**
     * 스킬의 태그 목록을 조회한다.
     */
    fun findTagsBySkillId(skillId: UUID): List<String> =
        jdbcTemplate.query(
            "SELECT tag FROM skill_tags WHERE skill_id = ? ORDER BY tag",
            { rs, _ -> rs.getString("tag") },
            skillId,
        )

    /**
     * 스킬의 태그를 저장한다. 기존 태그를 모두 삭제 후 새로 삽입한다.
     */
    fun saveTags(
        skillId: UUID,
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
                    ps.setObject(1, skillId)
                    ps.setString(2, tags[i])
                }

                override fun getBatchSize(): Int = tags.size
            },
        )
    }

    /**
     * 스킬의 모든 태그를 삭제한다.
     */
    fun deleteBySkillId(skillId: UUID) {
        jdbcTemplate.update("DELETE FROM skill_tags WHERE skill_id = ?", skillId)
    }
}
