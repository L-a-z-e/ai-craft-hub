package com.aicrafthub.community.adapter.outbound.persistence

import com.aicrafthub.community.application.port.outbound.FollowRepository
import com.aicrafthub.community.application.port.outbound.FollowUserInfo
import com.aicrafthub.community.domain.model.Follow
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class FollowRepositoryAdapter(
    private val jpaRepository: FollowJpaRepository,
    private val jdbcTemplate: JdbcTemplate,
) : FollowRepository {
    override fun save(follow: Follow): Follow {
        val entity =
            FollowJpaEntity(
                id = follow.id.value,
                followerId = follow.followerId,
                followingId = follow.followingId,
                createdAt = follow.createdAt,
            )
        jpaRepository.save(entity)
        return follow
    }

    override fun delete(
        followerId: UUID,
        followingId: UUID,
    ) {
        jpaRepository.deleteByFollowerIdAndFollowingId(followerId, followingId)
    }

    override fun exists(
        followerId: UUID,
        followingId: UUID,
    ): Boolean = jpaRepository.existsByFollowerIdAndFollowingId(followerId, followingId)

    override fun countFollowers(userId: UUID): Long = jpaRepository.countByFollowingId(userId)

    override fun countFollowing(userId: UUID): Long = jpaRepository.countByFollowerId(userId)

    override fun findFollowing(
        userId: UUID,
        page: Int,
        size: Int,
    ): List<FollowUserInfo> {
        val sql =
            """
            SELECT f.following_id AS user_id, u.nickname, f.created_at
            FROM follows f
            LEFT JOIN users u ON u.id = f.following_id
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
        }, userId, size, page * size)
    }

    override fun findFollowers(
        userId: UUID,
        page: Int,
        size: Int,
    ): List<FollowUserInfo> {
        val sql =
            """
            SELECT f.follower_id AS user_id, u.nickname, f.created_at
            FROM follows f
            LEFT JOIN users u ON u.id = f.follower_id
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
        }, userId, size, page * size)
    }
}
