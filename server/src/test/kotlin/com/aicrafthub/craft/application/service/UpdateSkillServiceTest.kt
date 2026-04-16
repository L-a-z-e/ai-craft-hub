package com.aicrafthub.craft.application.service

import com.aicrafthub.craft.application.dto.skill.UpdateSkillCommand
import com.aicrafthub.craft.application.dto.skill.UpdateSkillMdCommand
import com.aicrafthub.craft.application.port.outbound.component.SkillComponentRepository
import com.aicrafthub.craft.application.port.outbound.skill.SkillRepository
import com.aicrafthub.craft.application.service.skill.UpdateSkillService
import com.aicrafthub.craft.domain.exception.SkillNotFoundException
import com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillStatus
import com.aicrafthub.craft.domain.model.skill.Skill
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.math.BigDecimal
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("UpdateSkillService")
class UpdateSkillServiceTest {
    private val skillRepository = mockk<SkillRepository>()
    private val skillComponentRepository = mockk<SkillComponentRepository>()
    private lateinit var service: UpdateSkillService

    private val authorId = UUID.randomUUID()
    private val skillId = SkillId.generate()

    @BeforeEach
    fun setUp() {
        service =
            UpdateSkillService(
                skillRepository = skillRepository,
                skillComponentRepository = skillComponentRepository,
            )
    }

    @Nested
    @DisplayName("스킬 메타데이터 수정")
    inner class Update {
        @Test
        fun `should_updateMetadata_when_draftSkill`() {
            val skill = createTestSkill()
            val skillSlot = slot<Skill>()

            every { skillRepository.findById(skillId) } returns skill
            every { skillRepository.save(capture(skillSlot)) } answers { skillSlot.captured }
            every { skillComponentRepository.findBySkillId(skillId) } returns emptyList()

            val command =
                UpdateSkillCommand(
                    skillId = skillId.value,
                    title = "Updated Title",
                    description = "Updated description",
                    tags = listOf("ai", "kotlin"),
                )
            val result = service.update(command, authorId)

            assertEquals("Updated Title", result.title)
            assertEquals("Updated description", result.description)
            assertEquals(listOf("ai", "kotlin"), result.tags)
            verify { skillRepository.save(any()) }
        }

        @Test
        fun `should_throw_when_notOwner`() {
            val skill = createTestSkill()
            val otherId = UUID.randomUUID()

            every { skillRepository.findById(skillId) } returns skill

            val command = UpdateSkillCommand(skillId = skillId.value, title = "New Title")

            assertThrows<SkillPermissionDeniedException> {
                service.update(command, otherId)
            }
        }

        @Test
        fun `should_throw_when_skillNotFound`() {
            every { skillRepository.findById(skillId) } returns null

            val command = UpdateSkillCommand(skillId = skillId.value, title = "New Title")

            assertThrows<SkillNotFoundException> {
                service.update(command, authorId)
            }
        }

        @Test
        fun `should_updatePrice_when_provided`() {
            val skill = createTestSkill()
            val skillSlot = slot<Skill>()

            every { skillRepository.findById(skillId) } returns skill
            every { skillRepository.save(capture(skillSlot)) } answers { skillSlot.captured }
            every { skillComponentRepository.findBySkillId(skillId) } returns emptyList()

            val command =
                UpdateSkillCommand(
                    skillId = skillId.value,
                    price = BigDecimal("9900"),
                )
            val result = service.update(command, authorId)

            assertEquals(BigDecimal("9900"), result.price)
        }

        @Test
        fun `should_updateCategory_when_validCategoryId`() {
            val skill = createTestSkill()
            val newCategoryId = UUID.randomUUID()
            val skillSlot = slot<Skill>()

            every { skillRepository.findById(skillId) } returns skill
            every { skillRepository.save(capture(skillSlot)) } answers { skillSlot.captured }
            every { skillComponentRepository.findBySkillId(skillId) } returns emptyList()

            val command =
                UpdateSkillCommand(
                    skillId = skillId.value,
                    categoryId = newCategoryId,
                )
            val result = service.update(command, authorId)

            assertEquals(newCategoryId, result.categoryId)
        }

        @Test
        fun `should_throw_when_invalidLicense`() {
            val skill = createTestSkill()

            every { skillRepository.findById(skillId) } returns skill

            val command =
                UpdateSkillCommand(
                    skillId = skillId.value,
                    license = "INVALID_LICENSE",
                )

            assertThrows<com.aicrafthub.craft.domain.exception.InvalidComponentException> {
                service.update(command, authorId)
            }
        }
    }

    @Nested
    @DisplayName("SKILL.md 수정")
    inner class UpdateSkillMd {
        @Test
        fun `should_updateSkillMd_when_draftSkill`() {
            val skill = createTestSkill()
            val skillSlot = slot<Skill>()

            every { skillRepository.findById(skillId) } returns skill
            every { skillRepository.save(capture(skillSlot)) } answers { skillSlot.captured }
            every { skillComponentRepository.findBySkillId(skillId) } returns emptyList()

            val newContent = "# Updated SKILL.md\n\nNew content here."
            val command = UpdateSkillMdCommand(skillId = skillId.value, content = newContent)
            val result = service.updateSkillMd(command, authorId)

            assertEquals(newContent, result.skillMd)
            verify { skillRepository.save(any()) }
        }

        @Test
        fun `should_throw_when_notOwnerForSkillMd`() {
            val skill = createTestSkill()
            val otherId = UUID.randomUUID()

            every { skillRepository.findById(skillId) } returns skill

            val command = UpdateSkillMdCommand(skillId = skillId.value, content = "some content")

            assertThrows<SkillPermissionDeniedException> {
                service.updateSkillMd(command, otherId)
            }
        }

        @Test
        fun `should_throw_when_skillNotFoundForSkillMd`() {
            every { skillRepository.findById(skillId) } returns null

            val command = UpdateSkillMdCommand(skillId = skillId.value, content = "some content")

            assertThrows<SkillNotFoundException> {
                service.updateSkillMd(command, authorId)
            }
        }
    }

    private fun createTestSkill(status: SkillStatus = SkillStatus.DRAFT): Skill =
        Skill(
            id = skillId,
            authorId = authorId,
            title = "Test Skill",
            description = "A test skill description",
            status = status,
        )
}
