package com.aicrafthub.community.adapter.outbound.persistence.discussion

import com.aicrafthub.community.application.port.outbound.discussion.DiscussionRepository
import com.aicrafthub.community.application.port.outbound.discussion.DiscussionWithReplyCount
import com.aicrafthub.community.domain.model.discussion.Discussion
import com.aicrafthub.community.domain.model.discussion.DiscussionId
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
        val saved = jpaRepository.save(entity)
        return toDomain(saved)
    }

    override fun findById(id: DiscussionId): Discussion? {
        val entity = jpaRepository.findByPublicIdAndDeletedAtIsNull(id.value) ?: return null
        return toDomain(entity)
    }

    override fun delete(id: DiscussionId) {
        val entity = jpaRepository.findByPublicIdAndDeletedAtIsNull(id.value) ?: return
        jpaRepository.deleteById(entity.id)
    }

    override fun findQuestionsBySkillId(
        skillId: UUID,
        page: Int,
        size: Int,
    ): List<DiscussionWithReplyCount> {
        val internalSkillId = resolveSkillInternalId(skillId) ?: return emptyList()
        val sql =
            """
            SELECT d.*, u.public_id AS author_public_id,
                   COALESCE(rc.reply_count, 0) AS reply_count
            FROM discussions d
            JOIN users u ON u.id = d.author_id
            LEFT JOIN (
                SELECT parent_id, COUNT(*) AS reply_count
                FROM discussions
                WHERE parent_id IS NOT NULL AND deleted_at IS NULL
                GROUP BY parent_id
            ) rc ON rc.parent_id = d.id
            WHERE d.skill_id = ? AND d.parent_id IS NULL AND d.deleted_at IS NULL
            ORDER BY d.created_at DESC
            LIMIT ? OFFSET ?
            """.trimIndent()

        return jdbcTemplate.query(sql, { rs, _ ->
            val parentInternalId = rs.getLong("parent_id").takeIf { it != 0L }
            val parentDiscussionId = parentInternalId?.let { resolveDiscussionPublicId(it) }
            DiscussionWithReplyCount(
                discussion =
                    Discussion(
                        id = DiscussionId(rs.getObject("public_id", UUID::class.java)),
                        internalId = rs.getLong("id"),
                        skillId = skillId,
                        authorId = rs.getObject("author_public_id", UUID::class.java),
                        parentId = parentDiscussionId,
                        depth = rs.getShort("depth"),
                        title = rs.getString("title"),
                        content = rs.getString("content"),
                        isAccepted = rs.getBoolean("is_accepted"),
                        deletedAt = rs.getTimestamp("deleted_at")?.toInstant(),
                        createdAt = rs.getTimestamp("created_at").toInstant(),
                        updatedAt = rs.getTimestamp("updated_at").toInstant(),
                    ),
                replyCount = rs.getInt("reply_count"),
            )
        }, internalSkillId, size, page * size)
    }

    override fun countQuestionsBySkillId(skillId: UUID): Long {
        val internalSkillId = resolveSkillInternalId(skillId) ?: return 0L
        return jdbcTemplate.queryForObject(
            "SELECT COUNT(*) FROM discussions WHERE skill_id = ? AND parent_id IS NULL AND deleted_at IS NULL",
            Long::class.java,
            internalSkillId,
        ) ?: 0L
    }

    override fun findRepliesByParentId(parentId: DiscussionId): List<Discussion> {
        val entity = jpaRepository.findByPublicId(parentId.value) ?: return emptyList()
        return jdbcTemplate.query(
            """
            SELECT d.*, u.public_id AS author_public_id, s.public_id AS skill_public_id
            FROM discussions d
            JOIN users u ON u.id = d.author_id
            JOIN skills s ON s.id = d.skill_id
            WHERE d.parent_id = ? AND d.deleted_at IS NULL
            ORDER BY d.created_at ASC
            """.trimIndent(),
            { rs, _ ->
                Discussion(
                    id = DiscussionId(rs.getObject("public_id", UUID::class.java)),
                    internalId = rs.getLong("id"),
                    skillId = rs.getObject("skill_public_id", UUID::class.java),
                    authorId = rs.getObject("author_public_id", UUID::class.java),
                    parentId = parentId,
                    depth = rs.getShort("depth"),
                    title = rs.getString("title"),
                    content = rs.getString("content"),
                    isAccepted = rs.getBoolean("is_accepted"),
                    deletedAt = rs.getTimestamp("deleted_at")?.toInstant(),
                    createdAt = rs.getTimestamp("created_at").toInstant(),
                    updatedAt = rs.getTimestamp("updated_at").toInstant(),
                )
            },
            entity.id,
        )
    }

    override fun findRepliesTreeByQuestionId(questionId: DiscussionId): List<Discussion> {
        val questionEntity = jpaRepository.findByPublicId(questionId.value) ?: return emptyList()
        return jdbcTemplate.query(
            """
            WITH RECURSIVE reply_tree AS (
                SELECT d.*
                FROM discussions d
                WHERE d.parent_id = ? AND d.deleted_at IS NULL AND d.depth <= 5
                UNION ALL
                SELECT d.*
                FROM discussions d
                JOIN reply_tree rt ON d.parent_id = rt.id
                WHERE d.deleted_at IS NULL AND d.depth <= 5
            )
            SELECT rt.*, u.public_id AS author_public_id, s.public_id AS skill_public_id
            FROM reply_tree rt
            JOIN users u ON u.id = rt.author_id
            JOIN skills s ON s.id = rt.skill_id
            ORDER BY rt.depth ASC, rt.created_at ASC
            """.trimIndent(),
            { rs, _ ->
                val parentInternalId = rs.getLong("parent_id").takeIf { it != 0L }
                val parentDiscussionId = parentInternalId?.let { resolveDiscussionPublicId(it) }
                Discussion(
                    id = DiscussionId(rs.getObject("public_id", UUID::class.java)),
                    internalId = rs.getLong("id"),
                    skillId = rs.getObject("skill_public_id", UUID::class.java),
                    authorId = rs.getObject("author_public_id", UUID::class.java),
                    parentId = parentDiscussionId,
                    depth = rs.getShort("depth"),
                    title = rs.getString("title"),
                    content = rs.getString("content"),
                    isAccepted = rs.getBoolean("is_accepted"),
                    deletedAt = rs.getTimestamp("deleted_at")?.toInstant(),
                    createdAt = rs.getTimestamp("created_at").toInstant(),
                    updatedAt = rs.getTimestamp("updated_at").toInstant(),
                )
            },
            questionEntity.id,
        )
    }

    private fun toEntity(discussion: Discussion): DiscussionJpaEntity {
        val skillInternalId = resolveSkillInternalId(discussion.skillId) ?: 0L
        val authorInternalId = resolveUserInternalId(discussion.authorId) ?: 0L
        val parentInternalId = discussion.parentId?.let { resolveDiscussionInternalId(it) }
        return DiscussionJpaEntity(
            id = discussion.internalId,
            publicId = discussion.id.value,
            skillId = skillInternalId,
            authorId = authorInternalId,
            parentId = parentInternalId,
            depth = discussion.depth,
            title = discussion.title,
            content = discussion.content,
            isAccepted = discussion.isAccepted,
            deletedAt = discussion.deletedAt,
            createdAt = discussion.createdAt,
            updatedAt = discussion.updatedAt,
        )
    }

    private fun toDomain(entity: DiscussionJpaEntity): Discussion {
        val skillPublicId =
            resolveSkillPublicId(entity.skillId)
                ?: throw IllegalStateException(
                    "Discussion ${entity.publicId}의 skill을 찾을 수 없음: internalId=${entity.skillId}",
                )
        val authorPublicId =
            resolveUserPublicId(entity.authorId)
                ?: throw IllegalStateException(
                    "Discussion ${entity.publicId}의 author를 찾을 수 없음: internalId=${entity.authorId}",
                )
        val parentDiscussionId = entity.parentId?.let { resolveDiscussionPublicId(it) }
        return Discussion(
            id = DiscussionId(entity.publicId),
            internalId = entity.id,
            skillId = skillPublicId,
            authorId = authorPublicId,
            parentId = parentDiscussionId,
            depth = entity.depth,
            title = entity.title,
            content = entity.content,
            isAccepted = entity.isAccepted,
            deletedAt = entity.deletedAt,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
        )
    }

    /** skills.public_id(UUID) → skills.id(Long) 조회 */
    private fun resolveSkillInternalId(skillId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM skills WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                skillId,
            ).firstOrNull()

    /** skills.id(Long) → skills.public_id(UUID) 조회 */
    private fun resolveSkillPublicId(internalId: Long): UUID? =
        jdbcTemplate
            .query(
                "SELECT public_id FROM skills WHERE id = ?",
                { rs, _ -> rs.getObject("public_id", UUID::class.java) },
                internalId,
            ).firstOrNull()

    /** users.public_id(UUID) → users.id(Long) 조회 */
    private fun resolveUserInternalId(userId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM users WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                userId,
            ).firstOrNull()

    /** users.id(Long) → users.public_id(UUID) 조회 */
    private fun resolveUserPublicId(internalId: Long): UUID? =
        jdbcTemplate
            .query(
                "SELECT public_id FROM users WHERE id = ?",
                { rs, _ -> rs.getObject("public_id", UUID::class.java) },
                internalId,
            ).firstOrNull()

    /** discussions.public_id(UUID) → discussions.id(Long) 조회 */
    private fun resolveDiscussionInternalId(discussionId: DiscussionId): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM discussions WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                discussionId.value,
            ).firstOrNull()

    /** discussions.id(Long) → DiscussionId(UUID) 조회 */
    private fun resolveDiscussionPublicId(internalId: Long): DiscussionId? =
        jdbcTemplate
            .query(
                "SELECT public_id FROM discussions WHERE id = ?",
                { rs, _ -> rs.getObject("public_id", UUID::class.java) },
                internalId,
            ).firstOrNull()
            ?.let { DiscussionId(it) }
}
