package com.aicrafthub.market.application.service

import com.aicrafthub.market.application.port.outbound.similar.SimilarSkillItem
import com.aicrafthub.market.application.port.outbound.similar.SimilarSkillPort
import com.aicrafthub.market.application.service.similar.GetSimilarSkillsService
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("GetSimilarSkillsService")
class GetSimilarSkillsServiceTest {
    private val similarSkillPort = mockk<SimilarSkillPort>()
    private lateinit var service: GetSimilarSkillsService

    @BeforeEach
    fun setUp() {
        service = GetSimilarSkillsService(similarSkillPort)
    }

    @Nested
    @DisplayName("유사 스킬 조회")
    inner class GetSimilarSkills {
        @Test
        fun `should_getSimilar_when_skillExists`() {
            val skillId = UUID.randomUUID()
            val similar1 = createSimilarSkillItem()
            val similar2 = createSimilarSkillItem()

            every { similarSkillPort.findSimilarSkills(skillId, 5) } returns listOf(similar1, similar2)

            val result = service.getSimilarSkills(skillId, 5)

            assertEquals(2, result.size)
            assertEquals(similar1.id, result[0].id)
            assertEquals(similar1.title, result[0].title)
            assertEquals(similar1.similarity, result[0].similarity)
            verify { similarSkillPort.findSimilarSkills(skillId, 5) }
        }

        @Test
        fun `should_returnEmpty_when_noSimilar`() {
            val skillId = UUID.randomUUID()

            every { similarSkillPort.findSimilarSkills(skillId, 5) } returns emptyList()

            val result = service.getSimilarSkills(skillId, 5)

            assertTrue(result.isEmpty())
            verify { similarSkillPort.findSimilarSkills(skillId, 5) }
        }

        @Test
        fun `should_respectLimit_when_provided`() {
            val skillId = UUID.randomUUID()
            val limit = 3
            val items = (1..limit).map { createSimilarSkillItem() }

            every { similarSkillPort.findSimilarSkills(skillId, limit) } returns items

            val result = service.getSimilarSkills(skillId, limit)

            assertEquals(limit, result.size)
            verify { similarSkillPort.findSimilarSkills(skillId, limit) }
        }

        @Test
        fun `should_mapFields_when_itemReturned`() {
            val skillId = UUID.randomUUID()
            val item =
                createSimilarSkillItem(
                    title = "AI 글쓰기 도우미",
                    authorNickname = "writer",
                    tags = listOf("writing", "ai"),
                    similarity = 0.95,
                )

            every { similarSkillPort.findSimilarSkills(skillId, 5) } returns listOf(item)

            val result = service.getSimilarSkills(skillId, 5)

            assertEquals(1, result.size)
            val resultItem = result[0]
            assertEquals(item.id, resultItem.id)
            assertEquals("AI 글쓰기 도우미", resultItem.title)
            assertEquals("writer", resultItem.authorNickname)
            assertEquals(listOf("writing", "ai"), resultItem.tags)
            assertEquals(0.95, resultItem.similarity)
        }
    }

    // --- 헬퍼 ---

    private fun createSimilarSkillItem(
        id: UUID = UUID.randomUUID(),
        title: String = "유사 스킬 ${System.nanoTime()}",
        authorNickname: String? = "author",
        tags: List<String> = listOf("ai"),
        similarity: Double = 0.85,
    ): SimilarSkillItem =
        SimilarSkillItem(
            id = id,
            title = title,
            description = "유사 스킬 설명",
            authorNickname = authorNickname,
            categoryName = null,
            tags = tags,
            avgRating = 4.0,
            reviewCount = 5,
            thumbnailUrl = null,
            similarity = similarity,
        )
}
