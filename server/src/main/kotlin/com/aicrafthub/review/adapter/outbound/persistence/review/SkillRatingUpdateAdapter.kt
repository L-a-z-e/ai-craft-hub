package com.aicrafthub.review.adapter.outbound.persistence.review

import com.aicrafthub.review.application.port.outbound.review.SkillRatingUpdatePort
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

/** skill_stats 테이블의 avg_rating, review_count를 DB 집계로 갱신 (동시성 안전) */
@Repository
class SkillRatingUpdateAdapter(
    private val jdbcTemplate: JdbcTemplate,
) : SkillRatingUpdatePort {
    override fun recalculateFromDb(skillId: UUID) {
        jdbcTemplate.update(
            """
            UPDATE skill_stats SET
                avg_rating = COALESCE((SELECT ROUND(AVG(rating)::numeric, 2) FROM skill_reviews WHERE skill_id = (SELECT id FROM skills WHERE public_id = ?)), 0),
                review_count = (SELECT COUNT(*) FROM skill_reviews WHERE skill_id = (SELECT id FROM skills WHERE public_id = ?)),
                updated_at = NOW()
            WHERE skill_id = (SELECT id FROM skills WHERE public_id = ?)
            """.trimIndent(),
            skillId,
            skillId,
            skillId,
        )
    }
}
