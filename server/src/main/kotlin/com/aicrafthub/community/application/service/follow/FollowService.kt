package com.aicrafthub.community.application.service.follow

import com.aicrafthub.common.domain.event.UserFollowedEvent
import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.community.application.dto.shared.FollowStatusResult
import com.aicrafthub.community.application.dto.shared.FollowUserResult
import com.aicrafthub.community.application.port.inbound.follow.FollowPageResult
import com.aicrafthub.community.application.port.inbound.follow.FollowUseCase
import com.aicrafthub.community.application.port.outbound.CommunityUserInfoPort
import com.aicrafthub.community.application.port.outbound.follow.FollowRepository
import com.aicrafthub.community.domain.model.follow.Follow
import com.aicrafthub.community.domain.model.shared.CommunityErrorCode
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class FollowService(
    private val followRepository: FollowRepository,
    private val userInfoPort: CommunityUserInfoPort,
    private val eventPublisher: ApplicationEventPublisher,
) : FollowUseCase {
    override fun follow(
        followerId: UUID,
        followingId: UUID,
    ) {
        if (followerId == followingId) {
            throw BusinessException(CommunityErrorCode.SELF_FOLLOW_NOT_ALLOWED)
        }
        if (!userInfoPort.existsById(followingId)) {
            throw BusinessException(CommunityErrorCode.USER_NOT_FOUND)
        }
        if (followRepository.exists(followerId, followingId)) {
            throw BusinessException(CommunityErrorCode.ALREADY_FOLLOWING)
        }

        val follow = Follow.create(followerId, followingId)
        followRepository.save(follow)

        val followerNickname = userInfoPort.getNickname(followerId)
        eventPublisher.publishEvent(
            UserFollowedEvent(
                followerId = followerId,
                followingId = followingId,
                followerNickname = followerNickname ?: "사용자",
            ),
        )
    }

    override fun unfollow(
        followerId: UUID,
        followingId: UUID,
    ) {
        if (!followRepository.exists(followerId, followingId)) {
            throw BusinessException(CommunityErrorCode.NOT_FOLLOWING)
        }
        followRepository.delete(followerId, followingId)
    }

    @Transactional(readOnly = true)
    override fun getStatus(
        currentUserId: UUID,
        targetUserId: UUID,
    ): FollowStatusResult =
        FollowStatusResult(
            isFollowing = followRepository.exists(currentUserId, targetUserId),
            followerCount = followRepository.countFollowers(targetUserId),
            followingCount = followRepository.countFollowing(targetUserId),
        )

    @Transactional(readOnly = true)
    override fun getFollowingPage(
        userId: UUID,
        page: Int,
        size: Int,
    ): FollowPageResult {
        val items =
            followRepository.findFollowing(userId, page, size).map {
                FollowUserResult(userId = it.userId, nickname = it.nickname, followedAt = it.followedAt)
            }
        val total = followRepository.countFollowing(userId)
        val totalPages = if (size > 0) ((total + size - 1) / size).toInt() else 0
        return FollowPageResult(items = items, totalElements = total, totalPages = totalPages)
    }

    @Transactional(readOnly = true)
    override fun getFollowersPage(
        userId: UUID,
        page: Int,
        size: Int,
    ): FollowPageResult {
        val items =
            followRepository.findFollowers(userId, page, size).map {
                FollowUserResult(userId = it.userId, nickname = it.nickname, followedAt = it.followedAt)
            }
        val total = followRepository.countFollowers(userId)
        val totalPages = if (size > 0) ((total + size - 1) / size).toInt() else 0
        return FollowPageResult(items = items, totalElements = total, totalPages = totalPages)
    }
}
