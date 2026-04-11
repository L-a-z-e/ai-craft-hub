package com.aicrafthub.community.application.dto.shared

import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant
import java.util.UUID

@Schema(description = "팔로우 상태 정보")
data class FollowStatusResult(
    @Schema(description = "팔로우 여부")
    val isFollowing: Boolean,
    @Schema(description = "팔로워 수")
    val followerCount: Long,
    @Schema(description = "팔로잉 수")
    val followingCount: Long,
)

@Schema(description = "팔로우 사용자 정보")
data class FollowUserResult(
    @Schema(description = "사용자 ID")
    val userId: UUID,
    @Schema(description = "닉네임")
    val nickname: String?,
    @Schema(description = "팔로우 시각")
    val followedAt: Instant,
)
