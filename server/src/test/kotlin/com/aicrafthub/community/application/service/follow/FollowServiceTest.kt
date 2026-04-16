package com.aicrafthub.community.application.service.follow

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.community.application.port.outbound.CommunityUserInfoPort
import com.aicrafthub.community.application.port.outbound.follow.FollowRepository
import com.aicrafthub.community.application.port.outbound.follow.FollowUserInfo
import com.aicrafthub.community.domain.model.follow.Follow
import com.aicrafthub.community.domain.model.follow.FollowId
import com.aicrafthub.community.domain.model.shared.CommunityErrorCode
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.context.ApplicationEventPublisher
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("FollowService")
class FollowServiceTest {
    private val followRepository = mockk<FollowRepository>()
    private val userInfoPort = mockk<CommunityUserInfoPort>()
    private val eventPublisher = mockk<ApplicationEventPublisher>()
    private lateinit var service: FollowService

    private val followerId = UUID.randomUUID()
    private val followingId = UUID.randomUUID()

    @BeforeEach
    fun setUp() {
        service =
            FollowService(
                followRepository = followRepository,
                userInfoPort = userInfoPort,
                eventPublisher = eventPublisher,
            )
        justRun { eventPublisher.publishEvent(any<Any>()) }
    }

    @Nested
    @DisplayName("팔로우")
    inner class Follow {
        @Test
        fun `should_follow_when_validRequest`() {
            val saved = createTestFollow()

            every { userInfoPort.existsById(followingId) } returns true
            every { followRepository.exists(followerId, followingId) } returns false
            every { followRepository.save(any()) } returns saved
            every { userInfoPort.getNickname(followerId) } returns "팔로워닉네임"

            service.follow(followerId, followingId)

            verify { followRepository.save(any()) }
            verify { eventPublisher.publishEvent(any<Any>()) }
        }

        @Test
        fun `should_throw_when_selfFollow`() {
            val ex =
                assertThrows<BusinessException> {
                    service.follow(followerId, followerId)
                }
            assertEquals(CommunityErrorCode.SELF_FOLLOW_NOT_ALLOWED.code, ex.errorCode.code)
        }

        @Test
        fun `should_throw_when_userNotFound`() {
            every { userInfoPort.existsById(followingId) } returns false

            val ex =
                assertThrows<BusinessException> {
                    service.follow(followerId, followingId)
                }
            assertEquals(CommunityErrorCode.USER_NOT_FOUND.code, ex.errorCode.code)
        }

        @Test
        fun `should_throw_when_alreadyFollowing`() {
            every { userInfoPort.existsById(followingId) } returns true
            every { followRepository.exists(followerId, followingId) } returns true

            val ex =
                assertThrows<BusinessException> {
                    service.follow(followerId, followingId)
                }
            assertEquals(CommunityErrorCode.ALREADY_FOLLOWING.code, ex.errorCode.code)
        }
    }

    @Nested
    @DisplayName("언팔로우")
    inner class Unfollow {
        @Test
        fun `should_unfollow_when_following`() {
            every { followRepository.exists(followerId, followingId) } returns true
            justRun { followRepository.delete(followerId, followingId) }

            service.unfollow(followerId, followingId)

            verify { followRepository.delete(followerId, followingId) }
        }

        @Test
        fun `should_throw_when_notFollowing`() {
            every { followRepository.exists(followerId, followingId) } returns false

            val ex =
                assertThrows<BusinessException> {
                    service.unfollow(followerId, followingId)
                }
            assertEquals(CommunityErrorCode.NOT_FOLLOWING.code, ex.errorCode.code)
        }
    }

    @Nested
    @DisplayName("팔로우 상태 조회")
    inner class GetFollowStatus {
        @Test
        fun `should_getFollowStatus_when_requested`() {
            every { followRepository.exists(followerId, followingId) } returns true
            every { followRepository.countFollowers(followingId) } returns 10L
            every { followRepository.countFollowing(followingId) } returns 5L

            val result = service.getStatus(followerId, followingId)

            assertTrue(result.isFollowing)
            assertEquals(10L, result.followerCount)
            assertEquals(5L, result.followingCount)
        }

        @Test
        fun `should_return_notFollowing_when_notFollowed`() {
            every { followRepository.exists(followerId, followingId) } returns false
            every { followRepository.countFollowers(followingId) } returns 0L
            every { followRepository.countFollowing(followingId) } returns 0L

            val result = service.getStatus(followerId, followingId)

            assertFalse(result.isFollowing)
        }
    }

    @Nested
    @DisplayName("팔로워 목록 조회")
    inner class GetFollowers {
        @Test
        fun `should_getFollowers_when_requested`() {
            val followerInfoList =
                listOf(
                    FollowUserInfo(UUID.randomUUID(), "팔로워1", Instant.now()),
                    FollowUserInfo(UUID.randomUUID(), "팔로워2", Instant.now()),
                )
            every { followRepository.findFollowers(followingId, 0, 20) } returns followerInfoList
            every { followRepository.countFollowers(followingId) } returns 2L

            val result = service.getFollowersPage(followingId, 0, 20)

            assertEquals(2, result.items.size)
            assertEquals(2L, result.totalElements)
        }
    }

    @Nested
    @DisplayName("팔로잉 목록 조회")
    inner class GetFollowing {
        @Test
        fun `should_getFollowing_when_requested`() {
            val followingInfoList =
                listOf(
                    FollowUserInfo(UUID.randomUUID(), "팔로잉1", Instant.now()),
                )
            every { followRepository.findFollowing(followerId, 0, 20) } returns followingInfoList
            every { followRepository.countFollowing(followerId) } returns 1L

            val result = service.getFollowingPage(followerId, 0, 20)

            assertEquals(1, result.items.size)
            assertEquals(1L, result.totalElements)
        }
    }

    // --- 헬퍼 ---

    private fun createTestFollow(
        followerId: UUID = this.followerId,
        followingId: UUID = this.followingId,
    ) = Follow(
        id = FollowId.generate(),
        followerId = followerId,
        followingId = followingId,
        createdAt = Instant.now(),
    )
}
