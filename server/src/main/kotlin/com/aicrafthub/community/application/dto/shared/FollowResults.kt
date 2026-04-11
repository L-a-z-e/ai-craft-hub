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

@Schema(description = "팔로우 피드 스킬")
data class FeedSkillResult(
    @Schema(description = "스킬 ID")
    val id: UUID,
    @Schema(description = "스킬 제목")
    val title: String,
    @Schema(description = "스킬 설명")
    val description: String,
    @Schema(description = "작성자 ID")
    val authorId: UUID,
    @Schema(description = "작성자 닉네임")
    val authorNickname: String?,
    @Schema(description = "카테고리명")
    val categoryName: String?,
    @Schema(description = "태그 목록")
    val tags: List<String>,
    @Schema(description = "평균 평점")
    val avgRating: Double,
    @Schema(description = "리뷰 수")
    val reviewCount: Int,
    @Schema(description = "다운로드 수")
    val downloadCount: Int,
    @Schema(description = "썸네일 URL")
    val thumbnailUrl: String?,
    @Schema(description = "생성 시각")
    val createdAt: Instant,
)
