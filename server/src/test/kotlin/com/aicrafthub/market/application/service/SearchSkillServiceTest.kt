package com.aicrafthub.market.application.service

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.market.application.dto.search.SearchSkillCommand
import com.aicrafthub.market.application.port.outbound.search.AutocompleteSuggestion
import com.aicrafthub.market.application.port.outbound.search.MarketSkillDetail
import com.aicrafthub.market.application.port.outbound.search.SearchPort
import com.aicrafthub.market.application.port.outbound.search.SearchResult
import com.aicrafthub.market.application.service.search.SearchSkillService
import com.aicrafthub.market.domain.model.search.MarketSkillSummary
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("SearchSkillService")
class SearchSkillServiceTest {
    private val searchPort = mockk<SearchPort>()
    private lateinit var service: SearchSkillService

    @BeforeEach
    fun setUp() {
        service = SearchSkillService(searchPort)
    }

    @Nested
    @DisplayName("검색")
    inner class Search {
        @Test
        fun `should_search_when_keywordProvided`() {
            val command = SearchSkillCommand(query = "AI chatbot", page = 0, size = 20)
            val summary = createSummary()

            every { searchPort.search(any()) } returns
                SearchResult(
                    items = listOf(summary),
                    totalElements = 1L,
                    totalPages = 1,
                )

            val result = service.search(command)

            assertEquals(1, result.items.size)
            assertEquals(1L, result.totalElements)
            verify { searchPort.search(any()) }
        }

        @Test
        fun `should_returnEmpty_when_noResults`() {
            val command = SearchSkillCommand(query = "nonexistent", page = 0, size = 20)

            every { searchPort.search(any()) } returns
                SearchResult(
                    items = emptyList(),
                    totalElements = 0L,
                    totalPages = 0,
                )

            val result = service.search(command)

            assertTrue(result.items.isEmpty())
            assertEquals(0L, result.totalElements)
        }

        @Test
        fun `should_trimQuery_when_whitespaceProvided`() {
            val command = SearchSkillCommand(query = "  AI  ", page = 0, size = 20)

            every { searchPort.search(any()) } returns
                SearchResult(
                    items = emptyList(),
                    totalElements = 0L,
                    totalPages = 0,
                )

            service.search(command)

            verify { searchPort.search(match { it.query == "AI" }) }
        }
    }

    @Nested
    @DisplayName("상세 조회")
    inner class GetDetail {
        @Test
        fun `should_getDetail_when_published`() {
            val skillId = UUID.randomUUID()
            val detail = createDetail(skillId)

            every { searchPort.findPublishedById(skillId) } returns detail

            val result = service.getDetail(skillId)

            assertEquals(skillId, result.id)
            assertEquals("Test Skill", result.title)
        }

        @Test
        fun `should_throw_when_notPublished`() {
            val skillId = UUID.randomUUID()

            every { searchPort.findPublishedById(skillId) } returns null

            assertThrows<BusinessException> {
                service.getDetail(skillId)
            }
        }
    }

    @Nested
    @DisplayName("자동완성")
    inner class Autocomplete {
        @Test
        fun `should_autocomplete_when_queryProvided`() {
            val suggestions =
                listOf(
                    AutocompleteSuggestion("AI Chatbot", UUID.randomUUID()),
                    AutocompleteSuggestion("AI Writer", UUID.randomUUID()),
                )

            every { searchPort.autocomplete("AI", 5) } returns suggestions

            val result = service.autocomplete("AI", 5)

            assertEquals(2, result.size)
        }

        @Test
        fun `should_returnEmpty_when_blankQuery`() {
            val result = service.autocomplete("   ", 5)

            assertTrue(result.isEmpty())
        }

        @Test
        fun `should_clampLimit_when_exceedsMax`() {
            every { searchPort.autocomplete("AI", 10) } returns emptyList()

            service.autocomplete("AI", 20)

            verify { searchPort.autocomplete("AI", 10) }
        }
    }

    private fun createSummary(): MarketSkillSummary =
        MarketSkillSummary(
            id = UUID.randomUUID(),
            title = "Test Skill",
            description = "A test skill",
            authorId = UUID.randomUUID(),
            authorNickname = "testuser",
            categoryId = null,
            categoryName = "AI",
            tags = listOf("chatbot"),
            version = "1.0.0",
            license = "FREE_OPEN",
            avgRating = 4.5,
            reviewCount = 10,
            downloadCount = 100,
            thumbnailUrl = null,
            createdAt = Instant.now(),
        )

    private fun createDetail(skillId: UUID): MarketSkillDetail =
        MarketSkillDetail(
            id = skillId,
            title = "Test Skill",
            description = "A test skill description",
            authorId = UUID.randomUUID(),
            authorNickname = "testuser",
            categoryId = null,
            categoryName = null,
            tags = listOf("chatbot"),
            version = "1.0.0",
            license = "FREE_OPEN",
            skillMd = null,
            qualityScore = null,
            avgRating = 4.5,
            reviewCount = 10,
            downloadCount = 100,
            thumbnailUrl = null,
            createdAt = Instant.now(),
            updatedAt = Instant.now(),
        )
}
