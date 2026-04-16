package com.aicrafthub.craft.application.service

import com.aicrafthub.craft.application.port.outbound.category.CategoryRepository
import com.aicrafthub.craft.application.port.outbound.component.SkillComponentRepository
import com.aicrafthub.craft.application.port.outbound.skill.PagedResult
import com.aicrafthub.craft.application.port.outbound.skill.SkillRepository
import com.aicrafthub.craft.application.port.outbound.version.SkillVersionRepository
import com.aicrafthub.craft.application.service.skill.GetSkillService
import com.aicrafthub.craft.domain.exception.SkillNotFoundException
import com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException
import com.aicrafthub.craft.domain.model.category.Category
import com.aicrafthub.craft.domain.model.component.SkillComponent
import com.aicrafthub.craft.domain.model.shared.CategoryId
import com.aicrafthub.craft.domain.model.shared.ComponentType
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillLicense
import com.aicrafthub.craft.domain.model.shared.SkillStatus
import com.aicrafthub.craft.domain.model.skill.Skill
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("GetSkillService")
class GetSkillServiceTest {
    private val skillRepository = mockk<SkillRepository>()
    private val skillComponentRepository = mockk<SkillComponentRepository>()
    private val skillVersionRepository = mockk<SkillVersionRepository>()
    private val categoryRepository = mockk<CategoryRepository>()
    private lateinit var service: GetSkillService

    private val ownerId = UUID.randomUUID()
    private val otherId = UUID.randomUUID()
    private val skillId = SkillId.generate()

    @BeforeEach
    fun setUp() {
        service =
            GetSkillService(
                skillRepository = skillRepository,
                skillComponentRepository = skillComponentRepository,
                skillVersionRepository = skillVersionRepository,
                categoryRepository = categoryRepository,
            )
    }

    @Nested
    @DisplayName("공개 스킬 조회")
    inner class GetById {
        @Test
        fun `should_getById_when_publishedSkill`() {
            val skill = createSkill(status = SkillStatus.PUBLISHED)
            every { skillRepository.findById(skillId) } returns skill
            every { skillComponentRepository.findBySkillId(skillId) } returns emptyList()

            val result = service.getById(skillId.value)

            assertNotNull(result)
            assertEquals(skillId.value, result.id)
            assertEquals(SkillStatus.PUBLISHED.name, result.status)
        }

        @Test
        fun `should_throw_when_nonOwnerViewsDraft`() {
            val skill = createSkill(status = SkillStatus.DRAFT)
            every { skillRepository.findById(skillId) } returns skill

            // DRAFT 상태 스킬은 공개 조회 시 NotFound 처리
            assertThrows<SkillNotFoundException> {
                service.getById(skillId.value)
            }
            verify(exactly = 0) { skillComponentRepository.findBySkillId(any()) }
        }

        @Test
        fun `should_throw_when_skillNotFound`() {
            every { skillRepository.findById(skillId) } returns null

            assertThrows<SkillNotFoundException> {
                service.getById(skillId.value)
            }
        }

        @Test
        fun `should_throw_when_archivedSkill`() {
            val skill = createSkill(status = SkillStatus.ARCHIVED)
            every { skillRepository.findById(skillId) } returns skill

            assertThrows<SkillNotFoundException> {
                service.getById(skillId.value)
            }
        }

        @Test
        fun `should_includeComponents_when_publishedSkill`() {
            val skill = createSkill(status = SkillStatus.PUBLISHED)
            val components = listOf(createComponent(skillId))
            every { skillRepository.findById(skillId) } returns skill
            every { skillComponentRepository.findBySkillId(skillId) } returns components

            val result = service.getById(skillId.value)

            assertEquals(1, result.components.size)
        }
    }

    @Nested
    @DisplayName("소유자 전용 스킬 조회")
    inner class GetByIdForOwner {
        @Test
        fun `should_getById_when_ownerViewsDraft`() {
            val skill = createSkill(authorId = ownerId, status = SkillStatus.DRAFT)
            every { skillRepository.findById(skillId) } returns skill
            every { skillComponentRepository.findBySkillId(skillId) } returns emptyList()

            val result = service.getByIdForOwner(skillId.value, ownerId)

            assertNotNull(result)
            assertEquals(SkillStatus.DRAFT.name, result.status)
            assertEquals(ownerId, result.authorId)
        }

        @Test
        fun `should_throw_when_nonOwnerViewsDraft`() {
            val skill = createSkill(authorId = ownerId, status = SkillStatus.DRAFT)
            every { skillRepository.findById(skillId) } returns skill

            assertThrows<SkillPermissionDeniedException> {
                service.getByIdForOwner(skillId.value, otherId)
            }
            verify(exactly = 0) { skillComponentRepository.findBySkillId(any()) }
        }

        @Test
        fun `should_throw_when_skillNotFound`() {
            every { skillRepository.findById(skillId) } returns null

            assertThrows<SkillNotFoundException> {
                service.getByIdForOwner(skillId.value, ownerId)
            }
        }

        @Test
        fun `should_getForEdit_when_owner`() {
            val skill = createSkill(authorId = ownerId, status = SkillStatus.DRAFT)
            val components = listOf(createComponent(skillId), createComponent(skillId))
            every { skillRepository.findById(skillId) } returns skill
            every { skillComponentRepository.findBySkillId(skillId) } returns components

            val result = service.getByIdForOwner(skillId.value, ownerId)

            assertEquals(2, result.components.size)
        }
    }

    @Nested
    @DisplayName("내 스킬 목록 조회")
    inner class ListByAuthor {
        @Test
        fun `should_listMySkills_when_authenticated`() {
            val skills =
                listOf(
                    createSkill(authorId = ownerId, status = SkillStatus.DRAFT),
                    createSkill(authorId = ownerId, status = SkillStatus.PUBLISHED),
                )
            every {
                skillRepository.findByAuthorId(ownerId, null, 0, 20)
            } returns
                PagedResult(
                    items = skills,
                    totalElements = 2L,
                    totalPages = 1,
                )
            every { categoryRepository.findByIds(any()) } returns emptyList()

            val result = service.listByAuthor(ownerId, null, 0, 20)

            assertEquals(2, result.items.size)
            assertEquals(2L, result.totalElements)
            assertEquals(1, result.totalPages)
        }

        @Test
        fun `should_listMySkills_when_filterByStatus`() {
            val publishedSkill = createSkill(authorId = ownerId, status = SkillStatus.PUBLISHED)
            every {
                skillRepository.findByAuthorId(ownerId, SkillStatus.PUBLISHED, 0, 20)
            } returns
                PagedResult(
                    items = listOf(publishedSkill),
                    totalElements = 1L,
                    totalPages = 1,
                )
            every { categoryRepository.findByIds(any()) } returns emptyList()

            val result = service.listByAuthor(ownerId, "PUBLISHED", 0, 20)

            assertEquals(1, result.items.size)
            assertEquals(SkillStatus.PUBLISHED.name, result.items.first().status)
        }

        @Test
        fun `should_throw_when_invalidStatusString`() {
            assertThrows<Exception> {
                service.listByAuthor(ownerId, "INVALID_STATUS", 0, 20)
            }
        }

        @Test
        fun `should_resolveCategory_when_skillHasCategory`() {
            val categoryId = CategoryId(UUID.randomUUID())
            val skill = createSkill(authorId = ownerId, categoryId = categoryId)
            val category =
                Category(
                    id = categoryId,
                    name = "AI 도구",
                    slug = "ai-tools",
                )
            every {
                skillRepository.findByAuthorId(ownerId, null, 0, 20)
            } returns
                PagedResult(
                    items = listOf(skill),
                    totalElements = 1L,
                    totalPages = 1,
                )
            every { categoryRepository.findByIds(setOf(categoryId)) } returns listOf(category)

            val result = service.listByAuthor(ownerId, null, 0, 20)

            assertEquals("AI 도구", result.items.first().categoryName)
        }

        @Test
        fun `should_returnEmptyList_when_noSkills`() {
            every {
                skillRepository.findByAuthorId(ownerId, null, 0, 20)
            } returns
                PagedResult(
                    items = emptyList(),
                    totalElements = 0L,
                    totalPages = 0,
                )

            val result = service.listByAuthor(ownerId, null, 0, 20)

            assertEquals(0, result.items.size)
            assertEquals(0L, result.totalElements)
        }
    }

    private fun createSkill(
        id: SkillId = skillId,
        authorId: UUID = ownerId,
        status: SkillStatus = SkillStatus.DRAFT,
        categoryId: CategoryId? = null,
    ): Skill =
        Skill(
            id = id,
            authorId = authorId,
            title = "테스트 스킬",
            description = "테스트 설명",
            status = status,
            license = SkillLicense.FREE_OPEN,
            categoryId = categoryId,
        )

    // @JvmInline value class SkillComponentId 를 MockK relaxed mock 으로 생성하면
    // MockK 가 underlying UUID type 을 Object 로 반환해 ClassCastException 이 발생한다.
    // SkillComponent.create() 팩토리로 실제 인스턴스를 생성해야 한다.
    private fun createComponent(
        sid: SkillId = skillId,
        type: ComponentType = ComponentType.PROMPT,
        content: String = "test content",
    ): SkillComponent =
        SkillComponent.create(
            skillId = sid,
            type = type,
            content = content,
        )
}
