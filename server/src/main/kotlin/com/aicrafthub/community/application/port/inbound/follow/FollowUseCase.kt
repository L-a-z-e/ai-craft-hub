package com.aicrafthub.community.application.port.inbound.follow

import com.aicrafthub.community.application.dto.shared.FollowStatusResult
import com.aicrafthub.community.application.dto.shared.FollowUserResult
import java.util.UUID

/** 팔로우 관련 Input Port */
interface FollowUseCase {
    fun follow(
        followerId: UUID,
        followingId: UUID,
    )

    fun unfollow(
        followerId: UUID,
        followingId: UUID,
    )

    fun getStatus(
        currentUserId: UUID,
        targetUserId: UUID,
    ): FollowStatusResult

    fun getFollowingPage(
        userId: UUID,
        page: Int,
        size: Int,
    ): FollowPageResult

    fun getFollowersPage(
        userId: UUID,
        page: Int,
        size: Int,
    ): FollowPageResult
}

data class FollowPageResult(
    val items: List<FollowUserResult>,
    val totalElements: Long,
    val totalPages: Int,
)
