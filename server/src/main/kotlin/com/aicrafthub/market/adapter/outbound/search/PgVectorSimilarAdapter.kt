package com.aicrafthub.market.adapter.outbound.search

import com.aicrafthub.market.application.port.outbound.similar.SimilarSkillItem
import com.aicrafthub.market.application.port.outbound.similar.SimilarSkillPort
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.sql.ResultSet
import java.util.UUID

/**
 * PGVector cosine similarity 기반 유사 스킬 검색 어댑터.
 * V35 이후 skills.id = BIGINT, skills.public_id = UUID 구조 적용.
 * V39 이후 embedding = skill_embeddings 테이블, 통계 = skill_stats 테이블.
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
        // public_id로 ref 스킬의 embedding 을 가져와 cosine 유사도 기반 정렬
        val sql =
            """
            WITH ref AS (
                SELECT se.embedding
                FROM skills s
                INNER JOIN skill_embeddings se ON se.skill_id = s.id
                WHERE s.public_id = ?
            )
            SELECT s.public_id AS id, s.title, s.description,
                   up.nickname AS author_nickname,
                   c.name AS category_name,
                   COALESCE(ss.avg_rating, 0.0) AS avg_rating,
                   COALESCE(ss.review_count, 0) AS review_count,
                   s.thumbnail_url,
                   1 - (se.embedding <=> (SELECT embedding FROM ref)) AS similarity,
                   ARRAY_AGG(DISTINCT st.tag) FILTER (WHERE st.tag IS NOT NULL) AS tags
            FROM skills s
            INNER JOIN skill_embeddings se ON se.skill_id = s.id
            LEFT JOIN user_profiles up ON up.user_id = s.author_id
            LEFT JOIN categories c ON c.id = s.category_id
            LEFT JOIN skill_tags st ON st.skill_id = s.id
            LEFT JOIN skill_stats ss ON ss.skill_id = s.id
            WHERE s.public_id != ?
              AND s.status = 'PUBLISHED'
              AND EXISTS (SELECT 1 FROM ref)
            GROUP BY s.id, s.public_id, up.nickname, c.name,
                     ss.avg_rating, ss.review_count, se.embedding
            ORDER BY se.embedding <=> (SELECT embedding FROM ref)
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
            description = rs.getString("description") ?: "",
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
