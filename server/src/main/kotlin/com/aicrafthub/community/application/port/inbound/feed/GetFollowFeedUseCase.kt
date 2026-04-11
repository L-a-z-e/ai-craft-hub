package com.aicrafthub.community.application.port.inbound.feed

import com.aicrafthub.community.application.dto.feed.FeedSkillResult
import java.util.UUID

/** 팔로우 피드 Input Port */
interface GetFollowFeedUseCase {
    fun getFeed(
        userId: UUID,
        page: Int,
        size: Int,
    ): FeedPageResult
}

data class FeedPageResult(
    val items: List<FeedSkillResult>,
    val totalElements: Long,
    val totalPages: Int,
)
