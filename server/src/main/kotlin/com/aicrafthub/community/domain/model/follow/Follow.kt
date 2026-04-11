package com.aicrafthub.community.domain.model.follow

import com.aicrafthub.common.domain.model.BaseEntity
import java.time.Instant
import java.util.UUID

/** 팔로우 도메인 모델 */
class Follow(
    id: FollowId,
    val internalId: Long = 0L,
    val followerId: UUID,
    val followingId: UUID,
    createdAt: Instant = Instant.now(),
    updatedAt: Instant = createdAt,
) : BaseEntity<FollowId>(id, createdAt, updatedAt) {
    init {
        require(followerId != followingId) { "자기 자신을 팔로우할 수 없습니다" }
    }

    companion object {
        fun create(
            followerId: UUID,
            followingId: UUID,
        ): Follow =
            Follow(
                id = FollowId.generate(),
                followerId = followerId,
                followingId = followingId,
            )
    }
}
