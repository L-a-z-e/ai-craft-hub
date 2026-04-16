package com.aicrafthub.craft.application.service

import com.aicrafthub.craft.application.dto.skill.CreateSkillCommand
import com.aicrafthub.craft.application.port.outbound.category.CategoryRepository
import com.aicrafthub.craft.application.port.outbound.component.SkillComponentRepository
import com.aicrafthub.craft.application.port.outbound.skill.SkillRepository
import com.aicrafthub.craft.application.port.outbound.skill.SkillTemplatePort
import com.aicrafthub.craft.domain.exception.InvalidComponentException
import com.aicrafthub.craft.domain.model.category.Category
import com.aicrafthub.craft.domain.model.component.SkillComponent
import com.aicrafthub.craft.domain.model.shared.CategoryId
import com.aicrafthub.craft.domain.model.shared.SkillStatus
import com.aicrafthub.craft.domain.model.skill.Skill
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("CreateSkillService")
class CreateSkillServiceTest {
    private val skillRepository = mockk<SkillRepository>()
    private val skillComponentRepository = mockk<SkillComponentRepository>()
    private val categoryRepository = mockk<CategoryRepository>()
    private val skillTemplatePort = mockk<SkillTemplatePort>()
    private lateinit var service: com.aicrafthub.craft.application.service.skill.CreateSkillService

    private val authorId = UUID.randomUUID()

    @BeforeEach
    fun setUp() {
        service =
            com.aicrafthub.craft.application.service.skill.CreateSkillService(
                skillRepository = skillRepository,
                skillComponentRepository = skillComponentRepository,
                categoryRepository = categoryRepository,
                skillTemplatePort = skillTemplatePort,
            )
    }

    @Nested
    @DisplayName("스킬 생성")
    inner class Create {
        @Test
        fun `should_create_when_validInput`() {
            val command = createCommand()
            val skillSlot = slot<Skill>()

            every { skillRepository.save(capture(skillSlot)) } answers { skillSlot.captured }

            val result = service.create(command, authorId)

            assertNotNull(result)
            assertEquals("Test Skill", result.title)
            assertEquals(SkillStatus.DRAFT.name, result.status)
            assertEquals(authorId, skillSlot.captured.authorId)
        }

        @Test
        fun `should_createWithCategory_when_categoryIdProvided`() {
            val categoryId = UUID.randomUUID()
            val command = createCommand(categoryId = categoryId)
            val skillSlot = slot<Skill>()

            every { categoryRepository.findById(CategoryId(categoryId)) } returns mockk<Category>()
            every { skillRepository.save(capture(skillSlot)) } answers { skillSlot.captured }

            val result = service.create(command, authorId)

            assertNotNull(result)
            assertEquals(categoryId, skillSlot.captured.categoryId?.value)
        }

        @Test
        fun `should_throw_when_invalidCategory`() {
            val categoryId = UUID.randomUUID()
            val command = createCommand(categoryId = categoryId)

            every { categoryRepository.findById(CategoryId(categoryId)) } returns null

            assertThrows<IllegalArgumentException> {
                service.create(command, authorId)
            }
        }

        @Test
        fun `should_throw_when_invalidLicense`() {
            val command = createCommand(license = "INVALID_LICENSE")

            assertThrows<InvalidComponentException> {
                service.create(command, authorId)
            }
        }

        @Test
        fun `should_createWithTemplate_when_templateTypeProvided`() {
            val command = createCommand(templateType = "CHATBOT")
            val skillSlot = slot<Skill>()
            val componentSlots = mutableListOf<SkillComponent>()

            every { skillRepository.save(capture(skillSlot)) } answers { skillSlot.captured }
            every { skillTemplatePort.findTemplate("CHATBOT") } returns
                mockk {
                    every { components } returns
                        listOf(
                            mockk {
                                every { type } returns "PROMPT"
                                every { content } returns "You are a chatbot."
                            },
                        )
                }
            every { skillComponentRepository.save(capture(componentSlots)) } answers { firstArg() }

            val result = service.create(command, authorId)

            assertNotNull(result)
            assertTrue(result.components.isNotEmpty())
            verify(exactly = 1) { skillComponentRepository.save(any()) }
        }
    }

    private fun createCommand(
        title: String = "Test Skill",
        description: String = "A test skill description",
        categoryId: UUID? = null,
        license: String = "FREE_OPEN",
        templateType: String? = null,
    ): CreateSkillCommand =
        CreateSkillCommand(
            title = title,
            description = description,
            categoryId = categoryId,
            license = license,
            templateType = templateType,
        )
}
