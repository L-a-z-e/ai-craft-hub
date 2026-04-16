package com.aicrafthub.community.application.service.feed

import com.aicrafthub.community.application.port.outbound.CommunitySkillInfoPort
import com.aicrafthub.community.application.port.outbound.FeedResult
import com.aicrafthub.community.application.port.outbound.FeedSkillInfo
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("FollowFeedService")
class FollowFeedServiceTest {
    private val skillInfoPort = mockk<CommunitySkillInfoPort>()
    private lateinit var service: FollowFeedService

    private val userId = UUID.randomUUID()

    @BeforeEach
    fun setUp() {
        service = FollowFeedService(skillInfoPort = skillInfoPort)
    }

    @Nested
    @DisplayName("피드 조회")
    inner class GetFeed {
        @Test
        fun `should_getFeed_when_hasFollowing`() {
            val skillInfo1 = createFeedSkillInfo(title = "스킬A")
            val skillInfo2 = createFeedSkillInfo(title = "스킬B")
            val feedResult = FeedResult(items = listOf(skillInfo1, skillInfo2), totalElements = 2L)

            every { skillInfoPort.findFeedSkills(userId, 0, 20) } returns feedResult

            val result = service.getFeed(userId, 0, 20)

            assertEquals(2, result.items.size)
            assertEquals(2L, result.totalElements)
            assertEquals(1, result.totalPages)
            assertEquals("스킬A", result.items[0].title)
            assertEquals("스킬B", result.items[1].title)
        }

        @Test
        fun `should_returnEmpty_when_noFollowing`() {
            val feedResult = FeedResult(items = emptyList(), totalElements = 0L)

            every { skillInfoPort.findFeedSkills(userId, 0, 20) } returns feedResult

            val result = service.getFeed(userId, 0, 20)

            assertTrue(result.items.isEmpty())
            assertEquals(0L, result.totalElements)
            assertEquals(0, result.totalPages)
        }

        @Test
        fun `should_calculateTotalPages_correctly_when_multiplePages`() {
            val items = (1..3).map { createFeedSkillInfo(title = "스킬$it") }
            val feedResult = FeedResult(items = items, totalElements = 25L)

            every { skillInfoPort.findFeedSkills(userId, 0, 10) } returns feedResult

            val result = service.getFeed(userId, 0, 10)

            // totalElements=25, size=10 → totalPages=3
            assertEquals(3, result.totalPages)
        }
    }

    // --- 헬퍼 ---

    private fun createFeedSkillInfo(
        id: UUID = UUID.randomUUID(),
        title: String = "테스트 스킬",
        authorId: UUID = UUID.randomUUID(),
    ) = FeedSkillInfo(
        id = id,
        title = title,
        description = "스킬 설명",
        authorId = authorId,
        authorNickname = "작성자닉네임",
        categoryName = "AI",
        tags = listOf("kotlin", "spring"),
        avgRating = 4.5,
        reviewCount = 10,
        downloadCount = 100,
        thumbnailUrl = null,
        createdAt = Instant.now(),
    )
}
