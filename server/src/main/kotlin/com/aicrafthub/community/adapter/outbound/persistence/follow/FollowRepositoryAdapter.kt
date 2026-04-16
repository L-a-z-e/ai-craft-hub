package com.aicrafthub.community.adapter.outbound.persistence.follow

import com.aicrafthub.community.application.port.outbound.follow.FollowRepository
import com.aicrafthub.community.application.port.outbound.follow.FollowUserInfo
import com.aicrafthub.community.domain.model.follow.Follow
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class FollowRepositoryAdapter(
    private val jpaRepository: FollowJpaRepository,
    private val jdbcTemplate: JdbcTemplate,
) : FollowRepository {
    override fun save(follow: Follow): Follow {
        val followerInternalId = resolveUserInternalId(follow.followerId) ?: 0L
        val followingInternalId = resolveUserInternalId(follow.followingId) ?: 0L
        val entity =
            FollowJpaEntity(
                followerId = followerInternalId,
                followingId = followingInternalId,
                createdAt = follow.createdAt,
            )
        jpaRepository.save(entity)
        return follow
    }

    override fun delete(
        followerId: UUID,
        followingId: UUID,
    ) {
        val internalFollowerId = resolveUserInternalId(followerId) ?: return
        val internalFollowingId = resolveUserInternalId(followingId) ?: return
        jpaRepository.deleteByFollowerIdAndFollowingId(internalFollowerId, internalFollowingId)
    }

    override fun exists(
        followerId: UUID,
        followingId: UUID,
    ): Boolean {
        val internalFollowerId = resolveUserInternalId(followerId) ?: return false
        val internalFollowingId = resolveUserInternalId(followingId) ?: return false
        return jpaRepository.existsByFollowerIdAndFollowingId(internalFollowerId, internalFollowingId)
    }

    override fun countFollowers(userId: UUID): Long {
        val internalUserId = resolveUserInternalId(userId) ?: return 0L
        return jpaRepository.countByFollowingId(internalUserId)
    }

    override fun countFollowing(userId: UUID): Long {
        val internalUserId = resolveUserInternalId(userId) ?: return 0L
        return jpaRepository.countByFollowerId(internalUserId)
    }

    override fun findFollowing(
        userId: UUID,
        page: Int,
        size: Int,
    ): List<FollowUserInfo> {
        val internalUserId = resolveUserInternalId(userId) ?: return emptyList()
        val sql =
            """
            SELECT u.public_id AS user_id, up.nickname, f.created_at
            FROM follows f
            JOIN users u ON u.id = f.following_id
            LEFT JOIN user_profiles up ON up.user_id = f.following_id
            WHERE f.follower_id = ?
            ORDER BY f.created_at DESC
            LIMIT ? OFFSET ?
            """.trimIndent()
        return jdbcTemplate.query(sql, { rs, _ ->
            FollowUserInfo(
                userId = rs.getObject("user_id", UUID::class.java),
                nickname = rs.getString("nickname"),
                followedAt = rs.getTimestamp("created_at").toInstant(),
            )
        }, internalUserId, size, page * size)
    }

    override fun findFollowers(
        userId: UUID,
        page: Int,
        size: Int,
    ): List<FollowUserInfo> {
        val internalUserId = resolveUserInternalId(userId) ?: return emptyList()
        val sql =
            """
            SELECT u.public_id AS user_id, up.nickname, f.created_at
            FROM follows f
            JOIN users u ON u.id = f.follower_id
            LEFT JOIN user_profiles up ON up.user_id = f.follower_id
            WHERE f.following_id = ?
            ORDER BY f.created_at DESC
            LIMIT ? OFFSET ?
            """.trimIndent()
        return jdbcTemplate.query(sql, { rs, _ ->
            FollowUserInfo(
                userId = rs.getObject("user_id", UUID::class.java),
                nickname = rs.getString("nickname"),
                followedAt = rs.getTimestamp("created_at").toInstant(),
            )
        }, internalUserId, size, page * size)
    }

    /** users.public_id(UUID) → users.id(Long) 조회 */
    private fun resolveUserInternalId(userId: UUID): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM users WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                userId,
            ).firstOrNull()
}
