package com.aicrafthub.craft.adapter.outbound.parser

import com.aicrafthub.craft.domain.exception.SkillMdParseException
import com.aicrafthub.craft.domain.model.component.SkillComponent
import com.aicrafthub.craft.domain.model.shared.ComponentType
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillLicense
import com.aicrafthub.craft.domain.model.skill.Skill
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("SkillMdParserAdapter")
class SkillMdParserAdapterTest {
    private val parser = SkillMdParserAdapter()

    @Nested
    @DisplayName("파싱")
    inner class Parse {
        @Test
        fun `should_parseMetadata_when_validFrontmatter`() {
            val content =
                """
                |---
                |name: Test Skill
                |description: A test skill for parsing
                |version: 1.0.0
                |author: testuser
                |license: FREE_OPEN
                |category: coding
                |tags:
                |  - kotlin
                |  - testing
                |---
                |
                |## PROMPT
                |You are a helpful assistant.
                """.trimMargin()

            val result = parser.parse(content)

            assertEquals("Test Skill", result.metadata.name)
            assertEquals("A test skill for parsing", result.metadata.description)
            assertEquals("1.0.0", result.metadata.version)
            assertEquals("testuser", result.metadata.author)
            assertEquals("FREE_OPEN", result.metadata.license)
            assertEquals("coding", result.metadata.category)
            assertEquals(listOf("kotlin", "testing"), result.metadata.tags)
        }

        @Test
        fun `should_extractComponents_when_headingsExist`() {
            val content =
                """
                |---
                |name: Test Skill
                |description: A test skill
                |---
                |
                |## PROMPT
                |You are a helpful assistant.
                |
                |## CONTEXT
                |This is the context section.
                |It spans multiple lines.
                |
                |## OUTPUT
                |Expected output format.
                """.trimMargin()

            val result = parser.parse(content)

            assertEquals(3, result.components.size)
            assertEquals("PROMPT", result.components[0].type)
            assertEquals("You are a helpful assistant.", result.components[0].content)
            assertEquals("CONTEXT", result.components[1].type)
            assertTrue(result.components[1].content.contains("multiple lines"))
            assertEquals("OUTPUT", result.components[2].type)
        }

        @Test
        fun `should_throw_when_noFrontmatter`() {
            val content = "# Just a regular markdown file"

            assertThrows<SkillMdParseException> {
                parser.parse(content)
            }
        }

        @Test
        fun `should_throw_when_malformedYaml`() {
            val content =
                """
                |---
                |name: [invalid yaml
                |  : broken
                |---
                """.trimMargin()

            assertThrows<SkillMdParseException> {
                parser.parse(content)
            }
        }

        @Test
        fun `should_throw_when_missingClosingDelimiter`() {
            val content =
                """
                |---
                |name: Test Skill
                |description: Missing closing delimiter
                """.trimMargin()

            assertThrows<SkillMdParseException> {
                parser.parse(content)
            }
        }

        @Test
        fun `should_throw_when_missingNameField`() {
            val content =
                """
                |---
                |description: No name field
                |---
                """.trimMargin()

            assertThrows<SkillMdParseException> {
                parser.parse(content)
            }
        }

        @Test
        fun `should_throw_when_missingDescriptionField`() {
            val content =
                """
                |---
                |name: No description
                |---
                """.trimMargin()

            assertThrows<SkillMdParseException> {
                parser.parse(content)
            }
        }

        @Test
        fun `should_handleEmptyBody_when_noComponents`() {
            val content =
                """
                |---
                |name: Minimal Skill
                |description: Has no components
                |---
                """.trimMargin()

            val result = parser.parse(content)

            assertEquals("Minimal Skill", result.metadata.name)
            assertTrue(result.components.isEmpty())
        }

        @Test
        fun `should_parseModelCompatibility_when_present`() {
            val content =
                """
                |---
                |name: Model Specific
                |description: For specific models
                |model_compatibility:
                |  - gpt-4
                |  - claude-3
                |---
                """.trimMargin()

            val result = parser.parse(content)

            assertEquals(listOf("gpt-4", "claude-3"), result.metadata.modelCompatibility)
        }
    }

    @Nested
    @DisplayName("생성")
    inner class Generate {
        @Test
        fun `should_generateValidMd_when_fullSkill`() {
            val skill = createTestSkill()
            val components =
                listOf(
                    createComponent(ComponentType.PROMPT, "You are helpful.", 0),
                    createComponent(ComponentType.CONTEXT, "User context here.", 1),
                )

            val generated = parser.generate(skill, components)

            assertTrue(generated.startsWith("---"))
            assertTrue(generated.contains("name: Test Skill"))
            assertTrue(generated.contains("description: A test description"))
            assertTrue(generated.contains("version: '0.1.0'") || generated.contains("version: 0.1.0"))
            assertTrue(generated.contains("## PROMPT"))
            assertTrue(generated.contains("You are helpful."))
            assertTrue(generated.contains("## CONTEXT"))
            assertTrue(generated.contains("User context here."))
        }

        @Test
        fun `should_roundTrip_when_parseAndGenerate`() {
            val skill =
                createTestSkill(
                    tags = listOf("kotlin", "testing"),
                )
            val components =
                listOf(
                    createComponent(ComponentType.PROMPT, "You are a code reviewer.", 0),
                    createComponent(ComponentType.CONTEXT, "Review Kotlin code for best practices.", 1),
                )

            val generated = parser.generate(skill, components)
            val parsed = parser.parse(generated)

            assertEquals("Test Skill", parsed.metadata.name)
            assertEquals("A test description", parsed.metadata.description)
            assertEquals(2, parsed.components.size)
            assertEquals("PROMPT", parsed.components[0].type)
            assertEquals("You are a code reviewer.", parsed.components[0].content)
            assertEquals("CONTEXT", parsed.components[1].type)
            assertEquals("Review Kotlin code for best practices.", parsed.components[1].content)
        }

        @Test
        fun `should_includeTags_when_present`() {
            val skill = createTestSkill(tags = listOf("ai", "prompt"))
            val components = emptyList<SkillComponent>()

            val generated = parser.generate(skill, components)

            assertTrue(generated.contains("tags"))
            assertTrue(generated.contains("ai"))
            assertTrue(generated.contains("prompt"))
        }

        @Test
        fun `should_sortComponents_when_generated`() {
            val skillId = SkillId.generate()
            val components =
                listOf(
                    createComponent(ComponentType.OUTPUT, "Output format", 2, skillId),
                    createComponent(ComponentType.PROMPT, "Main prompt", 0, skillId),
                    createComponent(ComponentType.CONTEXT, "Context info", 1, skillId),
                )
            val skill = createTestSkill()

            val generated = parser.generate(skill, components)

            val promptIdx = generated.indexOf("## PROMPT")
            val contextIdx = generated.indexOf("## CONTEXT")
            val outputIdx = generated.indexOf("## OUTPUT")

            assertTrue(promptIdx < contextIdx, "PROMPT should come before CONTEXT")
            assertTrue(contextIdx < outputIdx, "CONTEXT should come before OUTPUT")
        }
    }

    private fun createTestSkill(tags: List<String> = emptyList()): Skill =
        Skill.create(
            authorId = UUID.randomUUID(),
            title = "Test Skill",
            description = "A test description",
            tags = tags,
            license = SkillLicense.FREE_OPEN,
        )

    private fun createComponent(
        type: ComponentType,
        content: String,
        orderIndex: Int,
        skillId: SkillId = SkillId.generate(),
    ): SkillComponent =
        SkillComponent.create(
            skillId = skillId,
            type = type,
            content = content,
            orderIndex = orderIndex,
        )
}
