package com.aicrafthub.craft.integration

import com.aicrafthub.auth.application.dto.shared.RegisterCommand
import com.aicrafthub.auth.application.port.inbound.user.RegisterUseCase
import com.aicrafthub.auth.integration.IntegrationTestBase
import com.aicrafthub.craft.application.dto.component.CreateComponentCommand
import com.aicrafthub.craft.application.dto.skill.CreateSkillCommand
import com.aicrafthub.craft.application.dto.skill.ImportSkillMdCommand
import com.aicrafthub.craft.application.dto.skill.PublishSkillCommand
import com.aicrafthub.craft.application.port.inbound.component.ManageComponentUseCase
import com.aicrafthub.craft.application.port.inbound.skill.CreateSkillUseCase
import com.aicrafthub.craft.application.port.inbound.skill.ExportSkillMdUseCase
import com.aicrafthub.craft.application.port.inbound.skill.ImportSkillMdUseCase
import com.aicrafthub.craft.application.port.inbound.skill.PublishSkillUseCase
import com.aicrafthub.craft.domain.exception.SkillNotFoundException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import java.util.UUID

@DisplayName("Skill Import/Export 통합 테스트")
class SkillImportExportIntegrationTest : IntegrationTestBase() {
    @Autowired
    private lateinit var registerUseCase: RegisterUseCase

    @Autowired
    private lateinit var createSkillUseCase: CreateSkillUseCase

    @Autowired
    private lateinit var publishSkillUseCase: PublishSkillUseCase

    @Autowired
    private lateinit var importSkillMdUseCase: ImportSkillMdUseCase

    @Autowired
    private lateinit var exportSkillMdUseCase: ExportSkillMdUseCase

    @Autowired
    private lateinit var manageComponentUseCase: ManageComponentUseCase

    /**
     * 테스트용 사용자를 생성하고 userId를 반환한다.
     */
    private fun createTestUser(): UUID {
        val suffix = (System.nanoTime() % 1_000_000).toString()
        val email = "ie-$suffix@test.com"
        val result =
            registerUseCase.register(
                RegisterCommand(
                    email = email,
                    password = "Test1234!",
                    nickname = "ie$suffix",
                ),
            )
        return result.user.id.value
    }

    /**
     * 유효한 SKILL.md 콘텐츠를 생성한다.
     */
    private fun buildValidSkillMd(
        name: String = "Import Test Skill",
        description: String = "임포트 테스트용 스킬",
    ): String =
        """
        |---
        |name: $name
        |description: $description
        |version: "1.0.0"
        |license: FREE_OPEN
        |tags:
        |  - test
        |  - import
        |---
        |
        |## PROMPT
        |당신은 전문 코드 리뷰어입니다. 제공된 코드를 분석하세요.
        |
        |## CONTEXT
        |코드 리뷰 시 보안, 성능, 가독성을 중점적으로 검토합니다.
        """.trimMargin()

    @Nested
    @DisplayName("Import Export")
    inner class `Import Export` {
        @Test
        fun `should_importSkillMd_when_validContent`() {
            val userId = createTestUser()
            val content = buildValidSkillMd()

            val result =
                importSkillMdUseCase.importSkillMd(
                    command = ImportSkillMdCommand(content = content),
                    authorId = userId,
                )

            assertNotNull(result.id)
            assertEquals("Import Test Skill", result.title)
            assertEquals("임포트 테스트용 스킬", result.description)
            assertEquals("DRAFT", result.status)
            assertEquals("FREE_OPEN", result.license)
            assertTrue(result.tags.contains("test"))
            assertTrue(result.tags.contains("import"))
            // PROMPT, CONTEXT 2개의 컴포넌트가 생성되어야 한다
            assertEquals(2, result.components.size)
            assertTrue(result.components.any { it.type == "PROMPT" })
            assertTrue(result.components.any { it.type == "CONTEXT" })
        }

        @Test
        fun `should_exportSkillMd_when_published`() {
            val userId = createTestUser()
            val skill =
                createSkillUseCase.create(
                    command =
                        CreateSkillCommand(
                            title = "Export Test Skill",
                            description = "익스포트 테스트용 스킬",
                            tags = listOf("export"),
                            license = "FREE_OPEN",
                        ),
                    authorId = userId,
                )
            manageComponentUseCase.createComponent(
                command =
                    CreateComponentCommand(
                        skillId = skill.id,
                        type = "PROMPT",
                        content = "프롬프트 내용입니다.",
                        orderIndex = 0,
                    ),
                authorId = userId,
            )
            publishSkillUseCase.publish(
                command = PublishSkillCommand(skillId = skill.id),
                authorId = userId,
            )

            val result = exportSkillMdUseCase.exportSkillMd(skill.id)

            assertNotNull(result.content)
            assertTrue(result.content.contains("Export Test Skill"))
            assertTrue(result.content.contains("익스포트 테스트용 스킬"))
            assertTrue(result.content.contains("PROMPT"))
            assertTrue(result.content.contains("프롬프트 내용입니다."))
            assertTrue(result.fileName.endsWith(".skill.md"))
        }

        @Test
        fun `should_return404_when_exportDraft`() {
            val userId = createTestUser()
            val skill =
                createSkillUseCase.create(
                    command =
                        CreateSkillCommand(
                            title = "Draft Export Test",
                            description = "DRAFT 상태 익스포트 시도",
                            license = "FREE_OPEN",
                        ),
                    authorId = userId,
                )

            // DRAFT 상태의 스킬은 export 불가 (SkillNotFoundException)
            assertThrows<SkillNotFoundException> {
                exportSkillMdUseCase.exportSkillMd(skill.id)
            }
        }

        @Test
        fun `should_roundTrip_when_importAndExport`() {
            val userId = createTestUser()
            val uniqueName = "RoundTrip Skill ${System.nanoTime()}"
            val originalContent =
                buildValidSkillMd(
                    name = uniqueName,
                    description = "라운드트립 검증용 스킬",
                )

            // 1. Import
            val imported =
                importSkillMdUseCase.importSkillMd(
                    command = ImportSkillMdCommand(content = originalContent),
                    authorId = userId,
                )
            assertEquals(uniqueName, imported.title)
            assertEquals("라운드트립 검증용 스킬", imported.description)

            // 2. PROMPT 컴포넌트가 이미 있으므로 바로 게시
            publishSkillUseCase.publish(
                command = PublishSkillCommand(skillId = imported.id),
                authorId = userId,
            )

            // 3. Export
            val exported = exportSkillMdUseCase.exportSkillMd(imported.id)

            // 4. 핵심 메타데이터와 컴포넌트가 보존되는지 검증
            assertTrue(exported.content.contains(uniqueName))
            assertTrue(exported.content.contains("라운드트립 검증용 스킬"))
            assertTrue(exported.content.contains("PROMPT"))
            assertTrue(exported.content.contains("CONTEXT"))
            assertTrue(exported.content.contains("전문 코드 리뷰어"))
        }
    }
}
