package com.aicrafthub.community.application.service.feed

import com.aicrafthub.community.application.dto.feed.FeedSkillResult
import com.aicrafthub.community.application.port.inbound.feed.FeedPageResult
import com.aicrafthub.community.application.port.inbound.feed.GetFollowFeedUseCase
import com.aicrafthub.community.application.port.outbound.CommunitySkillInfoPort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional(readOnly = true)
class FollowFeedService(
    private val skillInfoPort: CommunitySkillInfoPort,
) : GetFollowFeedUseCase {
    override fun getFeed(
        userId: UUID,
        page: Int,
        size: Int,
    ): FeedPageResult {
        val result = skillInfoPort.findFeedSkills(userId, page, size)

        val items =
            result.items.map {
                FeedSkillResult(
                    id = it.id,
                    title = it.title,
                    description = it.description,
                    authorId = it.authorId,
                    authorNickname = it.authorNickname,
                    categoryName = it.categoryName,
                    tags = it.tags,
                    avgRating = it.avgRating,
                    reviewCount = it.reviewCount,
                    downloadCount = it.downloadCount,
                    thumbnailUrl = it.thumbnailUrl,
                    createdAt = it.createdAt,
                )
            }

        val totalPages = if (size > 0) ((result.totalElements + size - 1) / size).toInt() else 0
        return FeedPageResult(items = items, totalElements = result.totalElements, totalPages = totalPages)
    }
}
