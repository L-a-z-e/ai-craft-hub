package com.aicrafthub.community.adapter.outbound.persistence

import com.aicrafthub.community.application.port.outbound.DiscussionRepository
import com.aicrafthub.community.application.port.outbound.DiscussionWithReplyCount
import com.aicrafthub.community.domain.model.Discussion
import com.aicrafthub.community.domain.model.DiscussionId
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class DiscussionRepositoryAdapter(
    private val jpaRepository: DiscussionJpaRepository,
    private val jdbcTemplate: JdbcTemplate,
) : DiscussionRepository {
    override fun save(discussion: Discussion): Discussion {
        val entity = toEntity(discussion)
        jpaRepository.save(entity)
        return discussion
    }

    override fun findById(id: DiscussionId): Discussion? {
        val entity = jpaRepository.findById(id.value).orElse(null) ?: return null
        return toDomain(entity)
    }

    override fun delete(id: DiscussionId) {
        jpaRepository.deleteById(id.value)
    }

    override fun findQuestionsBySkillId(
        skillId: UUID,
        page: Int,
        size: Int,
    ): List<DiscussionWithReplyCount> {
        val sql =
            """
            SELECT d.*,
                   COALESCE(rc.reply_count, 0) AS reply_count
            FROM discussions d
            LEFT JOIN (
                SELECT parent_id, COUNT(*) AS reply_count
                FROM discussions
                WHERE parent_id IS NOT NULL
                GROUP BY parent_id
            ) rc ON rc.parent_id = d.id
            WHERE d.skill_id = ? AND d.parent_id IS NULL
            ORDER BY d.created_at DESC
            LIMIT ? OFFSET ?
            """.trimIndent()

        return jdbcTemplate.query(sql, { rs, _ ->
            DiscussionWithReplyCount(
                discussion =
                    Discussion(
                        id = DiscussionId(rs.getObject("id", UUID::class.java)),
                        skillId = rs.getObject("skill_id", UUID::class.java),
                        authorId = rs.getObject("author_id", UUID::class.java),
                        parentId = rs.getObject("parent_id", UUID::class.java)?.let { DiscussionId(it) },
                        title = rs.getString("title"),
                        content = rs.getString("content"),
                        isAccepted = rs.getBoolean("is_accepted"),
                        createdAt = rs.getTimestamp("created_at").toInstant(),
                        updatedAt = rs.getTimestamp("updated_at").toInstant(),
                    ),
                replyCount = rs.getInt("reply_count"),
            )
        }, skillId, size, page * size)
    }

    override fun countQuestionsBySkillId(skillId: UUID): Long =
        jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM discussions WHERE skill_id = ? AND parent_id IS NULL",
            Long::class.java,
            skillId,
        ) ?: 0L

    override fun findRepliesByParentId(parentId: DiscussionId): List<Discussion> {
        val entities =
            jdbcTemplate.query(
                "SELECT * FROM discussions WHERE parent_id = ? ORDER BY created_at ASC",
                { rs, _ ->
                    Discussion(
                        id = DiscussionId(rs.getObject("id", UUID::class.java)),
                        skillId = rs.getObject("skill_id", UUID::class.java),
                        authorId = rs.getObject("author_id", UUID::class.java),
                        parentId = rs.getObject("parent_id", UUID::class.java)?.let { DiscussionId(it) },
                        title = rs.getString("title"),
                        content = rs.getString("content"),
                        isAccepted = rs.getBoolean("is_accepted"),
                        createdAt = rs.getTimestamp("created_at").toInstant(),
                        updatedAt = rs.getTimestamp("updated_at").toInstant(),
                    )
                },
                parentId.value,
            )
        return entities
    }

    private fun toEntity(discussion: Discussion): DiscussionJpaEntity =
        DiscussionJpaEntity(
            id = discussion.id.value,
            skillId = discussion.skillId,
            authorId = discussion.authorId,
            parentId = discussion.parentId?.value,
            title = discussion.title,
            content = discussion.content,
            isAccepted = discussion.isAccepted,
            createdAt = discussion.createdAt,
            updatedAt = discussion.updatedAt,
        )

    private fun toDomain(entity: DiscussionJpaEntity): Discussion =
        Discussion(
            id = DiscussionId(entity.id),
            skillId = entity.skillId,
            authorId = entity.authorId,
            parentId = entity.parentId?.let { DiscussionId(it) },
            title = entity.title,
            content = entity.content,
            isAccepted = entity.isAccepted,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
        )
}
