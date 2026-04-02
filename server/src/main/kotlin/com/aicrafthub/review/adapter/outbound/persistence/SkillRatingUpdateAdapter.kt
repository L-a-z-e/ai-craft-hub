package com.aicrafthub.review.adapter.outbound.persistence

import com.aicrafthub.review.application.port.outbound.SkillRatingUpdatePort
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

/** skills 테이블의 avg_rating, review_count를 DB 집계로 갱신 (동시성 안전) */
@Repository
class SkillRatingUpdateAdapter(
    private val jdbcTemplate: JdbcTemplate,
) : SkillRatingUpdatePort {

    override fun recalculateFromDb(skillId: UUID) {
        jdbcTemplate.update(
            """
            UPDATE skills SET
                avg_rating = COALESCE((SELECT ROUND(AVG(rating)::numeric, 2) FROM skill_reviews WHERE skill_id = ?), 0),
                review_count = (SELECT COUNT(*) FROM skill_reviews WHERE skill_id = ?),
                updated_at = NOW()
            WHERE id = ?
            """.trimIndent(),
            skillId,
            skillId,
            skillId,
        )
    }
}
