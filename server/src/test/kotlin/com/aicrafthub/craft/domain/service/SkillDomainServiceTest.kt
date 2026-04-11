package com.aicrafthub.craft.domain.service

import com.aicrafthub.craft.domain.exception.InvalidSkillStateException
import com.aicrafthub.craft.domain.exception.PublishRequirementException
import com.aicrafthub.craft.domain.model.component.SkillComponent
import com.aicrafthub.craft.domain.model.shared.ComponentType
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillStatus
import com.aicrafthub.craft.domain.model.skill.Skill
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertDoesNotThrow
import org.junit.jupiter.api.assertThrows
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("SkillDomainService")
class SkillDomainServiceTest {
    private val service = SkillDomainService()
    private val authorId = UUID.randomUUID()

    @Nested
    @DisplayName("상태 전이 검증")
    inner class ValidateStatusTransition {
        @Test
        fun `should_pass_when_draftToPublished`() {
            assertDoesNotThrow {
                service.validateStatusTransition(SkillStatus.DRAFT, SkillStatus.PUBLISHED)
            }
        }

        @Test
        fun `should_pass_when_publishedToArchived`() {
            assertDoesNotThrow {
                service.validateStatusTransition(SkillStatus.PUBLISHED, SkillStatus.ARCHIVED)
            }
        }

        @Test
        fun `should_pass_when_publishedToDraft`() {
            assertDoesNotThrow {
                service.validateStatusTransition(SkillStatus.PUBLISHED, SkillStatus.DRAFT)
            }
        }

        @Test
        fun `should_pass_when_archivedToDraft`() {
            assertDoesNotThrow {
                service.validateStatusTransition(SkillStatus.ARCHIVED, SkillStatus.DRAFT)
            }
        }

        @Test
        fun `should_throw_when_draftToArchived`() {
            assertThrows<InvalidSkillStateException> {
                service.validateStatusTransition(SkillStatus.DRAFT, SkillStatus.ARCHIVED)
            }
        }

        @Test
        fun `should_throw_when_archivedToPublished`() {
            assertThrows<InvalidSkillStateException> {
                service.validateStatusTransition(SkillStatus.ARCHIVED, SkillStatus.PUBLISHED)
            }
        }

        @Test
        fun `should_throw_when_draftToDraft`() {
            assertThrows<InvalidSkillStateException> {
                service.validateStatusTransition(SkillStatus.DRAFT, SkillStatus.DRAFT)
            }
        }
    }

    @Nested
    @DisplayName("게시 요구사항 검증")
    inner class ValidatePublishRequirements {
        @Test
        fun `should_pass_when_allRequirementsMet`() {
            val skill = createTestSkill(title = "Valid Title", description = "Valid Description")
            val components = listOf(createPromptComponent("Prompt content"))

            assertDoesNotThrow {
                service.validatePublishRequirements(skill, components)
            }
        }

        @Test
        fun `should_throw_when_titleBlank`() {
            val skill = createTestSkill(title = "", description = "Valid Description")
            val components = listOf(createPromptComponent("Prompt content"))

            val exception =
                assertThrows<PublishRequirementException> {
                    service.validatePublishRequirements(skill, components)
                }
            assert(exception.message!!.contains("제목"))
        }

        @Test
        fun `should_throw_when_descriptionBlank`() {
            val skill = createTestSkill(title = "Valid Title", description = "")
            val components = listOf(createPromptComponent("Prompt content"))

            val exception =
                assertThrows<PublishRequirementException> {
                    service.validatePublishRequirements(skill, components)
                }
            assert(exception.message!!.contains("설명"))
        }

        @Test
        fun `should_throw_when_noPromptComponent`() {
            val skill = createTestSkill(title = "Valid Title", description = "Valid Description")
            val components = listOf(createComponent(ComponentType.CONTEXT, "Some context"))

            val exception =
                assertThrows<PublishRequirementException> {
                    service.validatePublishRequirements(skill, components)
                }
            assert(exception.message!!.contains("Prompt"))
        }

        @Test
        fun `should_throw_when_emptyPromptContent`() {
            val skill = createTestSkill(title = "Valid Title", description = "Valid Description")
            val components = listOf(createPromptComponent(""))

            val exception =
                assertThrows<PublishRequirementException> {
                    service.validatePublishRequirements(skill, components)
                }
            assert(exception.message!!.contains("Prompt"))
        }

        @Test
        fun `should_throw_when_emptyComponents`() {
            val skill = createTestSkill(title = "Valid Title", description = "Valid Description")

            assertThrows<PublishRequirementException> {
                service.validatePublishRequirements(skill, emptyList())
            }
        }

        @Test
        fun `should_throw_when_multipleRequirementsMissing`() {
            val skill = createTestSkill(title = "", description = "")

            val exception =
                assertThrows<PublishRequirementException> {
                    service.validatePublishRequirements(skill, emptyList())
                }
            assert(exception.message!!.contains("제목"))
            assert(exception.message!!.contains("설명"))
            assert(exception.message!!.contains("Prompt"))
        }
    }

    private fun createTestSkill(
        title: String = "Test Skill",
        description: String = "A test skill description",
    ): Skill =
        Skill.create(
            authorId = authorId,
            title = title,
            description = description,
        )

    private fun createPromptComponent(content: String): SkillComponent = createComponent(ComponentType.PROMPT, content)

    private fun createComponent(
        type: ComponentType,
        content: String,
    ): SkillComponent =
        SkillComponent.create(
            skillId = SkillId.generate(),
            type = type,
            content = content,
        )
}
