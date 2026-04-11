package com.aicrafthub.market.adapter.outbound.search

import com.aicrafthub.market.application.port.outbound.similar.SimilarSkillItem
import com.aicrafthub.market.application.port.outbound.similar.SimilarSkillPort
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.util.UUID

/**
 * PGVector cosine similarity 기반 유사 스킬 검색 어댑터.
 * market 모듈에서 craft 도메인 모델 없이 JdbcTemplate으로 직접 조회.
 */
@Repository
class PgVectorSimilarAdapter(
    private val jdbcTemplate: JdbcTemplate,
) : SimilarSkillPort {
    override fun findSimilarSkills(
        skillId: UUID,
        limit: Int,
    ): List<SimilarSkillItem> {
        val sql =
            """
            WITH ref AS (
                SELECT embedding FROM skills WHERE id = ? AND embedding IS NOT NULL
            )
            SELECT s.id, s.title, s.description,
                   u.nickname AS author_nickname,
                   c.name AS category_name,
                   s.avg_rating, s.review_count, s.thumbnail_url,
                   1 - (s.embedding <=> ref.embedding) AS similarity,
                   ARRAY_AGG(DISTINCT st.tag) FILTER (WHERE st.tag IS NOT NULL) AS tags
            FROM skills s, ref
            LEFT JOIN users u ON u.id = s.author_id
            LEFT JOIN categories c ON c.id = s.category_id
            LEFT JOIN skill_tags st ON st.skill_id = s.id
            WHERE s.id != ?
              AND s.status = 'PUBLISHED'
              AND s.embedding IS NOT NULL
            GROUP BY s.id, u.nickname, c.name
            ORDER BY s.embedding <=> ref.embedding
            LIMIT ?
            """.trimIndent()

        return jdbcTemplate.query(sql, { rs, _ -> mapToItem(rs) }, skillId, skillId, limit)
    }

    @Suppress("kotlin:S6518")
    private fun mapToItem(rs: ResultSet): SimilarSkillItem {
        val tagsArray = rs.getArray("tags")

        @Suppress("UNCHECKED_CAST")
        val tags = (tagsArray?.array as? Array<String>)?.toList() ?: emptyList()

        return SimilarSkillItem(
            id = rs.getObject("id", UUID::class.java),
            title = rs.getString("title"),
            description = rs.getString("description"),
            authorNickname = rs.getString("author_nickname"),
            categoryName = rs.getString("category_name"),
            tags = tags,
            avgRating = rs.getDouble("avg_rating"),
            reviewCount = rs.getInt("review_count"),
            thumbnailUrl = rs.getString("thumbnail_url"),
            similarity = rs.getDouble("similarity"),
        )
    }
}
