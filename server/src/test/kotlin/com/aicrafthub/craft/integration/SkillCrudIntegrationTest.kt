package com.aicrafthub.craft.integration

import com.aicrafthub.auth.application.dto.shared.RegisterCommand
import com.aicrafthub.auth.application.port.inbound.user.EmailLoginUseCase
import com.aicrafthub.auth.application.port.inbound.user.RegisterUseCase
import com.aicrafthub.auth.integration.IntegrationTestBase
import com.aicrafthub.craft.application.dto.component.CreateComponentCommand
import com.aicrafthub.craft.application.dto.skill.ArchiveSkillCommand
import com.aicrafthub.craft.application.dto.skill.CreateSkillCommand
import com.aicrafthub.craft.application.dto.skill.PublishSkillCommand
import com.aicrafthub.craft.application.dto.skill.UpdateSkillCommand
import com.aicrafthub.craft.application.port.inbound.component.ManageComponentUseCase
import com.aicrafthub.craft.application.port.inbound.skill.ArchiveSkillUseCase
import com.aicrafthub.craft.application.port.inbound.skill.CreateSkillUseCase
import com.aicrafthub.craft.application.port.inbound.skill.GetSkillUseCase
import com.aicrafthub.craft.application.port.inbound.skill.ListMySkillsUseCase
import com.aicrafthub.craft.application.port.inbound.skill.PublishSkillUseCase
import com.aicrafthub.craft.application.port.inbound.skill.UpdateSkillUseCase
import com.aicrafthub.craft.application.port.inbound.version.GetVersionsUseCase
import com.aicrafthub.craft.domain.exception.SkillNotFoundException
import com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.beans.factory.annotation.Autowired
import java.util.UUID

@DisplayName("Skill CRUD 통합 테스트")
class SkillCrudIntegrationTest : IntegrationTestBase() {
    @Autowired
    private lateinit var registerUseCase: RegisterUseCase

    @Autowired
    private lateinit var emailLoginUseCase: EmailLoginUseCase

    @Autowired
    private lateinit var createSkillUseCase: CreateSkillUseCase

    @Autowired
    private lateinit var updateSkillUseCase: UpdateSkillUseCase

    @Autowired
    private lateinit var getSkillUseCase: GetSkillUseCase

    @Autowired
    private lateinit var listMySkillsUseCase: ListMySkillsUseCase

    @Autowired
    private lateinit var publishSkillUseCase: PublishSkillUseCase

    @Autowired
    private lateinit var archiveSkillUseCase: ArchiveSkillUseCase

    @Autowired
    private lateinit var manageComponentUseCase: ManageComponentUseCase

    @Autowired
    private lateinit var getVersionsUseCase: GetVersionsUseCase

    /**
     * 테스트용 사용자를 생성하고 userId를 반환한다.
     */
    private fun createTestUser(): UUID {
        val suffix = (System.nanoTime() % 1_000_000).toString()
        val email = "skill-$suffix@test.com"
        val result =
            registerUseCase.register(
                RegisterCommand(
                    email = email,
                    password = "Test1234!",
                    nickname = "st$suffix",
                ),
            )
        return result.user.id.value
    }

    /**
     * 테스트용 스킬을 생성하고 결과를 반환한다.
     */
    private fun createTestSkill(authorId: UUID) =
        createSkillUseCase.create(
            command =
                CreateSkillCommand(
                    title = "테스트 스킬 ${System.nanoTime()}",
                    description = "통합 테스트용 스킬입니다.",
                    tags = listOf("test", "integration"),
                    license = "FREE_OPEN",
                ),
            authorId = authorId,
        )

    /**
     * PROMPT 컴포넌트를 추가하고 게시 가능한 상태로 만든다.
     */
    private fun addPromptComponent(
        skillId: UUID,
        authorId: UUID,
    ) = manageComponentUseCase.createComponent(
        command =
            CreateComponentCommand(
                skillId = skillId,
                type = "PROMPT",
                content = "당신은 코드 리뷰 전문가입니다. 제공된 코드를 분석하세요.",
                orderIndex = 0,
            ),
        authorId = authorId,
    )

    @Nested
    @DisplayName("스킬 CRUD 플로우")
    inner class `스킬 CRUD 플로우` {
        @Test
        fun `should_createSkill_when_authenticated`() {
            val userId = createTestUser()

            val result =
                createSkillUseCase.create(
                    command =
                        CreateSkillCommand(
                            title = "코드 리뷰 도우미",
                            description = "코드 리뷰를 자동화하는 AI 스킬",
                            tags = listOf("code-review", "automation"),
                            license = "FREE_OPEN",
                        ),
                    authorId = userId,
                )

            assertNotNull(result.id)
            assertEquals("코드 리뷰 도우미", result.title)
            assertEquals("코드 리뷰를 자동화하는 AI 스킬", result.description)
            assertEquals("DRAFT", result.status)
            assertEquals("FREE_OPEN", result.license)
            assertEquals(listOf("automation", "code-review"), result.tags.sorted())
            assertEquals("0.1.0", result.version)
            assertEquals(userId, result.authorId)
        }

        @Test
        fun `should_getMySkills_when_created`() {
            val userId = createTestUser()
            createTestSkill(userId)
            createTestSkill(userId)

            val result =
                listMySkillsUseCase.listByAuthor(
                    authorId = userId,
                    status = null,
                    page = 0,
                    size = 20,
                )

            assertTrue(result.items.size >= 2)
            assertEquals(0, result.page)
        }

        @Test
        fun `should_updateSkill_when_owner`() {
            val userId = createTestUser()
            val skill = createTestSkill(userId)

            val updated =
                updateSkillUseCase.update(
                    command =
                        UpdateSkillCommand(
                            skillId = skill.id,
                            title = "수정된 제목",
                            description = "수정된 설명",
                            tags = listOf("updated", "modified"),
                            license = "FREE_NO_MODIFY",
                        ),
                    authorId = userId,
                )

            assertEquals("수정된 제목", updated.title)
            assertEquals("수정된 설명", updated.description)
            assertEquals(listOf("modified", "updated"), updated.tags.sorted())
            assertEquals("FREE_NO_MODIFY", updated.license)
        }

        @Test
        fun `should_getSkillDetail_when_published`() {
            val userId = createTestUser()
            val skill = createTestSkill(userId)
            addPromptComponent(skill.id, userId)

            publishSkillUseCase.publish(
                command = PublishSkillCommand(skillId = skill.id),
                authorId = userId,
            )

            val result = getSkillUseCase.getById(skill.id)

            assertNotNull(result)
            assertEquals("PUBLISHED", result.status)
            assertEquals(skill.title, result.title)
        }

        @Test
        fun `should_return404_when_draftAndNotOwner`() {
            val userId = createTestUser()
            val skill = createTestSkill(userId)

            // DRAFT 상태의 스킬은 공개 조회 시 SkillNotFoundException 발생
            assertThrows<SkillNotFoundException> {
                getSkillUseCase.getById(skill.id)
            }

            // 다른 사용자가 소유자 전용 조회 시 SkillPermissionDeniedException 발생
            val otherUserId = createTestUser()
            assertThrows<SkillPermissionDeniedException> {
                getSkillUseCase.getByIdForOwner(skill.id, otherUserId)
            }
        }
    }

    @Nested
    @DisplayName("게시 플로우")
    inner class `게시 플로우` {
        @Test
        fun `should_publishSkill_when_draftWithPromptComponent`() {
            val userId = createTestUser()
            val skill = createTestSkill(userId)
            addPromptComponent(skill.id, userId)

            val result =
                publishSkillUseCase.publish(
                    command = PublishSkillCommand(skillId = skill.id),
                    authorId = userId,
                )

            assertEquals("PUBLISHED", result.status)
            assertEquals("1.0.0", result.version)
            assertNotNull(result.qualityScore)
        }

        @Test
        fun `should_createVersionSnapshot_when_published`() {
            val userId = createTestUser()
            val skill = createTestSkill(userId)
            addPromptComponent(skill.id, userId)

            publishSkillUseCase.publish(
                command = PublishSkillCommand(skillId = skill.id),
                authorId = userId,
            )

            val versions = getVersionsUseCase.getVersions(skill.id)

            assertTrue(versions.isNotEmpty())
            assertEquals("1.0.0", versions.first().version)
            assertEquals("첫 게시", versions.first().changelog)
        }

        @Test
        fun `should_archiveSkill_when_published`() {
            val userId = createTestUser()
            val skill = createTestSkill(userId)
            addPromptComponent(skill.id, userId)

            publishSkillUseCase.publish(
                command = PublishSkillCommand(skillId = skill.id),
                authorId = userId,
            )

            val result =
                archiveSkillUseCase.archive(
                    command = ArchiveSkillCommand(skillId = skill.id),
                    authorId = userId,
                )

            assertEquals("ARCHIVED", result.status)
        }
    }
}
