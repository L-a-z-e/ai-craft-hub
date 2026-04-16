package com.aicrafthub.craft.application.service

import com.aicrafthub.craft.application.dto.component.CreateComponentCommand
import com.aicrafthub.craft.application.dto.component.ReorderComponentsCommand
import com.aicrafthub.craft.application.dto.component.UpdateComponentCommand
import com.aicrafthub.craft.application.port.outbound.component.SkillComponentRepository
import com.aicrafthub.craft.application.port.outbound.skill.SkillRepository
import com.aicrafthub.craft.application.service.component.ComponentService
import com.aicrafthub.craft.application.service.component.ReorderComponentsService
import com.aicrafthub.craft.domain.exception.InvalidComponentException
import com.aicrafthub.craft.domain.exception.SkillNotFoundException
import com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException
import com.aicrafthub.craft.domain.model.component.SkillComponent
import com.aicrafthub.craft.domain.model.shared.ComponentType
import com.aicrafthub.craft.domain.model.shared.SkillComponentId
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillStatus
import com.aicrafthub.craft.domain.model.skill.Skill
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("ComponentService")
class ComponentServiceTest {
    private val skillRepository = mockk<SkillRepository>()
    private val skillComponentRepository = mockk<SkillComponentRepository>()
    private lateinit var componentService: ComponentService
    private lateinit var reorderService: ReorderComponentsService

    private val authorId = UUID.randomUUID()
    private val skillId = SkillId.generate()

    @BeforeEach
    fun setUp() {
        componentService =
            ComponentService(
                skillRepository = skillRepository,
                skillComponentRepository = skillComponentRepository,
            )
        reorderService =
            ReorderComponentsService(
                skillRepository = skillRepository,
                skillComponentRepository = skillComponentRepository,
            )
    }

    @Nested
    @DisplayName("컴포넌트 추가")
    inner class CreateComponent {
        @Test
        fun `should_addComponent_when_validInput`() {
            val skill = createTestSkill()
            val componentSlot = slot<SkillComponent>()

            every { skillRepository.findById(skillId) } returns skill
            every { skillComponentRepository.save(capture(componentSlot)) } answers { componentSlot.captured }

            val command =
                CreateComponentCommand(
                    skillId = skillId.value,
                    type = "PROMPT",
                    content = "You are a helpful assistant.",
                    orderIndex = 0,
                )
            val result = componentService.createComponent(command, authorId)

            assertEquals("PROMPT", result.type)
            assertEquals("You are a helpful assistant.", result.content)
            assertEquals(0, result.orderIndex)
            verify { skillComponentRepository.save(any()) }
        }

        @Test
        fun `should_throw_when_notSkillOwnerOnCreate`() {
            val skill = createTestSkill()
            val otherId = UUID.randomUUID()

            every { skillRepository.findById(skillId) } returns skill

            val command =
                CreateComponentCommand(
                    skillId = skillId.value,
                    type = "PROMPT",
                    content = "content",
                    orderIndex = 0,
                )

            assertThrows<SkillPermissionDeniedException> {
                componentService.createComponent(command, otherId)
            }
        }

        @Test
        fun `should_throw_when_skillNotFoundOnCreate`() {
            every { skillRepository.findById(skillId) } returns null

            val command =
                CreateComponentCommand(
                    skillId = skillId.value,
                    type = "PROMPT",
                    content = "content",
                    orderIndex = 0,
                )

            assertThrows<SkillNotFoundException> {
                componentService.createComponent(command, authorId)
            }
        }

        @Test
        fun `should_throw_when_invalidComponentType`() {
            val skill = createTestSkill()

            every { skillRepository.findById(skillId) } returns skill

            val command =
                CreateComponentCommand(
                    skillId = skillId.value,
                    type = "INVALID_TYPE",
                    content = "content",
                    orderIndex = 0,
                )

            assertThrows<InvalidComponentException> {
                componentService.createComponent(command, authorId)
            }
        }
    }

    @Nested
    @DisplayName("컴포넌트 수정")
    inner class UpdateComponent {
        @Test
        fun `should_updateComponent_when_owner`() {
            val component = createTestComponent()
            val componentSlot = slot<SkillComponent>()
            val skill = createTestSkill()

            every { skillComponentRepository.findById(component.id) } returns component
            every { skillRepository.findById(skillId) } returns skill
            every { skillComponentRepository.save(capture(componentSlot)) } answers { componentSlot.captured }

            val command =
                UpdateComponentCommand(
                    componentId = component.id.value,
                    content = "Updated content",
                )
            val result = componentService.updateComponent(command, authorId)

            assertEquals("Updated content", result.content)
            verify { skillComponentRepository.save(any()) }
        }

        @Test
        fun `should_throw_when_notSkillOwnerOnUpdate`() {
            val component = createTestComponent()
            val skill = createTestSkill()
            val otherId = UUID.randomUUID()

            every { skillComponentRepository.findById(component.id) } returns component
            every { skillRepository.findById(skillId) } returns skill

            val command =
                UpdateComponentCommand(
                    componentId = component.id.value,
                    content = "Updated content",
                )

            assertThrows<SkillPermissionDeniedException> {
                componentService.updateComponent(command, otherId)
            }
        }

        @Test
        fun `should_throw_when_componentNotFound`() {
            val componentId = SkillComponentId.generate()

            every { skillComponentRepository.findById(componentId) } returns null

            val command = UpdateComponentCommand(componentId = componentId.value, content = "content")

            assertThrows<InvalidComponentException> {
                componentService.updateComponent(command, authorId)
            }
        }
    }

    @Nested
    @DisplayName("컴포넌트 삭제")
    inner class DeleteComponent {
        @Test
        fun `should_deleteComponent_when_owner`() {
            val component = createTestComponent()
            val skill = createTestSkill()

            every { skillComponentRepository.findById(component.id) } returns component
            every { skillRepository.findById(skillId) } returns skill
            justRun { skillComponentRepository.deleteById(component.id) }

            componentService.deleteComponent(component.id.value, authorId)

            verify { skillComponentRepository.deleteById(component.id) }
        }

        @Test
        fun `should_throw_when_notSkillOwnerOnDelete`() {
            val component = createTestComponent()
            val skill = createTestSkill()
            val otherId = UUID.randomUUID()

            every { skillComponentRepository.findById(component.id) } returns component
            every { skillRepository.findById(skillId) } returns skill

            assertThrows<SkillPermissionDeniedException> {
                componentService.deleteComponent(component.id.value, otherId)
            }
        }
    }

    @Nested
    @DisplayName("컴포넌트 목록 조회")
    inner class GetComponents {
        @Test
        fun `should_getComponents_when_publishedSkill`() {
            val publishedSkill = createTestSkill(status = SkillStatus.PUBLISHED)
            val component = createTestComponent()

            every { skillRepository.findById(skillId) } returns publishedSkill
            every { skillComponentRepository.findBySkillId(skillId) } returns listOf(component)

            val results = componentService.getComponents(skillId.value)

            assertEquals(1, results.size)
            assertEquals(component.id.value, results[0].id)
        }

        @Test
        fun `should_throw_when_draftSkillOnGetComponents`() {
            val draftSkill = createTestSkill(status = SkillStatus.DRAFT)

            every { skillRepository.findById(skillId) } returns draftSkill

            // 공개 API에서는 DRAFT 상태 스킬 컴포넌트 노출 금지
            assertThrows<SkillNotFoundException> {
                componentService.getComponents(skillId.value)
            }
        }

        @Test
        fun `should_throw_when_skillNotFoundOnGetComponents`() {
            every { skillRepository.findById(skillId) } returns null

            assertThrows<SkillNotFoundException> {
                componentService.getComponents(skillId.value)
            }
        }
    }

    @Nested
    @DisplayName("컴포넌트 순서 변경")
    inner class ReorderComponents {
        @Test
        fun `should_reorder_when_validComponentIds`() {
            val skill = createTestSkill()
            val comp1 = createTestComponent(orderIndex = 1)
            val comp2 =
                SkillComponent(
                    id = SkillComponentId.generate(),
                    skillId = skillId,
                    type = ComponentType.CONTEXT,
                    content = "Context content",
                    orderIndex = 0,
                )

            every { skillRepository.findById(skillId) } returns skill
            every { skillComponentRepository.findBySkillId(skillId) } returns listOf(comp1, comp2)
            every { skillComponentRepository.save(any()) } answers { firstArg() }

            val command =
                ReorderComponentsCommand(
                    skillId = skillId.value,
                    authorId = authorId,
                    componentIds = listOf(comp2.id.value, comp1.id.value),
                )
            val results = reorderService.reorder(command)

            // comp2가 index 0, comp1이 index 1 이 되어야 함
            assertEquals(2, results.size)
            val resultByOriginalComp2 = results.find { it.id == comp2.id.value }
            val resultByOriginalComp1 = results.find { it.id == comp1.id.value }
            assertEquals(0, resultByOriginalComp2?.orderIndex)
            assertEquals(1, resultByOriginalComp1?.orderIndex)
        }

        @Test
        fun `should_throw_when_notSkillOwnerOnReorder`() {
            val skill = createTestSkill()
            val otherId = UUID.randomUUID()

            every { skillRepository.findById(skillId) } returns skill

            val command =
                ReorderComponentsCommand(
                    skillId = skillId.value,
                    authorId = otherId,
                    componentIds = emptyList(),
                )

            assertThrows<SkillPermissionDeniedException> {
                reorderService.reorder(command)
            }
        }

        @Test
        fun `should_throw_when_mismatchedComponentIds`() {
            val skill = createTestSkill()
            val component = createTestComponent()

            every { skillRepository.findById(skillId) } returns skill
            every { skillComponentRepository.findBySkillId(skillId) } returns listOf(component)

            val wrongId = UUID.randomUUID()
            val command =
                ReorderComponentsCommand(
                    skillId = skillId.value,
                    authorId = authorId,
                    componentIds = listOf(wrongId),
                )

            assertThrows<InvalidComponentException> {
                reorderService.reorder(command)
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

    private fun createTestComponent(orderIndex: Int = 0): SkillComponent =
        SkillComponent(
            id = SkillComponentId.generate(),
            skillId = skillId,
            type = ComponentType.PROMPT,
            content = "Test prompt content",
            orderIndex = orderIndex,
        )
}
