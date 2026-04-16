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
                """
                SELECT u.public_id FROM skills s
                JOIN users u ON u.id = s.author_id
                WHERE s.public_id = ?
                """.trimIndent(),
                { rs, _ -> rs.getObject("public_id", UUID::class.java) },
                skillId,
            ).firstOrNull()

    override fun existsPublished(skillId: UUID): Boolean {
        val count =
            jdbcTemplate.queryForObject(
                "SELECT COUNT(*) FROM skills WHERE public_id = ? AND status = 'PUBLISHED'",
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
        // follows.follower_id/following_id는 Long FK
        val followSubquery =
            "SELECT following_id FROM follows WHERE follower_id = (SELECT id FROM users WHERE public_id = ?)"

        val countSql =
            "SELECT COUNT(*) FROM skills WHERE author_id IN ($followSubquery) AND status = 'PUBLISHED'"
        val totalElements =
            jdbcTemplate.queryForObject(countSql, Long::class.java, userId) ?: 0L

        if (totalElements == 0L) return FeedResult(items = emptyList(), totalElements = 0)

        val dataSql =
            """
            SELECT s.public_id, s.title, s.description, u.public_id AS author_public_id, up.nickname AS author_nickname,
                   c.name AS category_name, COALESCE(ss.avg_rating, 0) AS avg_rating,
                   COALESCE(ss.review_count, 0) AS review_count,
                   COALESCE(ss.download_count, 0) AS download_count,
                   s.thumbnail_url, s.created_at,
                   ARRAY_AGG(DISTINCT st.tag) FILTER (WHERE st.tag IS NOT NULL) AS tags
            FROM skills s
            LEFT JOIN users u ON u.id = s.author_id
            LEFT JOIN user_profiles up ON up.user_id = s.author_id
            LEFT JOIN categories c ON c.id = s.category_id
            LEFT JOIN skill_stats ss ON ss.skill_id = s.id
            LEFT JOIN skill_tags st ON st.skill_id = s.id
            WHERE s.author_id IN ($followSubquery) AND s.status = 'PUBLISHED'
            GROUP BY s.public_id, s.title, s.description, u.public_id, up.nickname, c.name,
                     ss.avg_rating, ss.review_count, ss.download_count, s.thumbnail_url, s.created_at
            ORDER BY s.created_at DESC
            LIMIT ? OFFSET ?
            """.trimIndent()

        val items =
            jdbcTemplate.query(dataSql, { rs, _ ->
                val tagsArray = rs.getArray("tags")
                val tags = (tagsArray?.array as? Array<String>)?.toList() ?: emptyList()
                FeedSkillInfo(
                    id = rs.getObject("public_id", UUID::class.java),
                    title = rs.getString("title"),
                    description = rs.getString("description"),
                    authorId = rs.getObject("author_public_id", UUID::class.java),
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
