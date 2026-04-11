package com.aicrafthub.community.application.port.outbound.follow

import com.aicrafthub.community.domain.model.follow.Follow
import java.util.UUID

/** 팔로우 저장소 Output Port */
interface FollowRepository {
    fun save(follow: Follow): Follow

    fun delete(
        followerId: UUID,
        followingId: UUID,
    )

    fun exists(
        followerId: UUID,
        followingId: UUID,
    ): Boolean

    fun countFollowers(userId: UUID): Long

    fun countFollowing(userId: UUID): Long

    fun findFollowing(
        userId: UUID,
        page: Int,
        size: Int,
    ): List<FollowUserInfo>

    fun findFollowers(
        userId: UUID,
        page: Int,
        size: Int,
    ): List<FollowUserInfo>
}

/** 팔로우 목록 조회 결과 */
data class FollowUserInfo(
    val userId: UUID,
    val nickname: String?,
    val followedAt: java.time.Instant,
)
