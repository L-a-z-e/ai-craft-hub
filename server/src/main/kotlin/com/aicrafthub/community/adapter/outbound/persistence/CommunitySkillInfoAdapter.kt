package com.aicrafthub.community.adapter.outbound.persistence

import com.aicrafthub.community.application.port.outbound.CommunitySkillInfoPort
import com.aicrafthub.community.application.port.outbound.FeedResult
import com.aicrafthub.community.application.port.outbound.FeedSkillInfo
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

/** ACL: skills 테이블 직접 쿼리 (모듈 경계 유지) */
@Repository
class CommunitySkillInfoAdapter(
    private val jdbcTemplate: JdbcTemplate,
) : CommunitySkillInfoPort {
    override fun getAuthorId(skillId: UUID): UUID? =
        jdbcTemplate
            .query(
                "SELECT author_id FROM skills WHERE id = ?",
                { rs, _ -> rs.getObject("author_id", UUID::class.java) },
                skillId,
            ).firstOrNull()

    override fun existsPublished(skillId: UUID): Boolean {
        val count =
            jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM skills WHERE id = ? AND status = 'PUBLISHED'",
                Long::class.java,
                skillId,
            ) ?: 0L
        return count > 0
    }

    @Suppress("UNCHECKED_CAST")
    override fun findFeedSkills(
        userId: UUID,
        page: Int,
        size: Int,
    ): FeedResult {
        val followSubquery = "SELECT following_id FROM follows WHERE follower_id = ?"

        val countSql =
            "SELECT COUNT(*) FROM skills WHERE author_id IN ($followSubquery) AND status = 'PUBLISHED'"
        val totalElements =
            jdbcTemplate.queryForObject(countSql, Long::class.java, userId) ?: 0L

        if (totalElements == 0L) return FeedResult(items = emptyList(), totalElements = 0)

        val dataSql =
            """
            SELECT s.id, s.title, s.description, s.author_id, u.nickname AS author_nickname,
                   c.name AS category_name, s.avg_rating, s.review_count, s.download_count,
                   s.thumbnail_url, s.created_at,
                   ARRAY_AGG(DISTINCT st.tag) FILTER (WHERE st.tag IS NOT NULL) AS tags
            FROM skills s
            LEFT JOIN users u ON u.id = s.author_id
            LEFT JOIN categories c ON c.id = s.category_id
            LEFT JOIN skill_tags st ON st.skill_id = s.id
            WHERE s.author_id IN ($followSubquery) AND s.status = 'PUBLISHED'
            GROUP BY s.id, u.nickname, c.name
            ORDER BY s.created_at DESC
            LIMIT ? OFFSET ?
            """.trimIndent()

        val items =
            jdbcTemplate.query(dataSql, { rs, _ ->
                val tagsArray = rs.getArray("tags")
                val tags = (tagsArray?.array as? Array<String>)?.toList() ?: emptyList()
                FeedSkillInfo(
                    id = rs.getObject("id", UUID::class.java),
                    title = rs.getString("title"),
                    description = rs.getString("description"),
                    authorId = rs.getObject("author_id", UUID::class.java),
                    authorNickname = rs.getString("author_nickname"),
                    categoryName = rs.getString("category_name"),
                    tags = tags,
                    avgRating = rs.getDouble("avg_rating"),
                    reviewCount = rs.getInt("review_count"),
                    downloadCount = rs.getInt("download_count"),
                    thumbnailUrl = rs.getString("thumbnail_url"),
                    createdAt = rs.getTimestamp("created_at").toInstant(),
                )
            }, userId, size, page * size)

        return FeedResult(items = items, totalElements = totalElements)
    }
}
