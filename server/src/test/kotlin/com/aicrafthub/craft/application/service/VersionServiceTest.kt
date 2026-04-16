package com.aicrafthub.craft.application.service

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.craft.application.dto.skill.CreateVersionCommand
import com.aicrafthub.craft.application.port.outbound.skill.SkillRepository
import com.aicrafthub.craft.application.port.outbound.version.SkillVersionRepository
import com.aicrafthub.craft.application.service.version.VersionService
import com.aicrafthub.craft.domain.exception.SkillNotFoundException
import com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException
import com.aicrafthub.craft.domain.exception.VersionConflictException
import com.aicrafthub.craft.domain.model.shared.SemanticVersion
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillStatus
import com.aicrafthub.craft.domain.model.shared.SkillVersionId
import com.aicrafthub.craft.domain.model.skill.Skill
import com.aicrafthub.craft.domain.model.version.SkillVersion
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("VersionService")
class VersionServiceTest {
    private val skillRepository = mockk<SkillRepository>()
    private val skillVersionRepository = mockk<SkillVersionRepository>()
    private lateinit var service: VersionService

    private val authorId = UUID.randomUUID()
    private val skillId = SkillId.generate()

    @BeforeEach
    fun setUp() {
        service =
            VersionService(
                skillRepository = skillRepository,
                skillVersionRepository = skillVersionRepository,
            )
    }

    @Nested
    @DisplayName("버전 생성")
    inner class CreateVersion {
        @Test
        fun `should_createVersion_when_majorBump`() {
            val skill = createTestSkill(version = SemanticVersion.FIRST_RELEASE)

            every { skillRepository.findById(skillId) } returns skill
            every {
                skillVersionRepository.existsBySkillIdAndVersion(skillId, SemanticVersion("2.0.0"))
            } returns false
            every { skillRepository.save(any()) } answers { firstArg() }
            every { skillVersionRepository.save(any()) } answers { createTestSkillVersion(SemanticVersion("2.0.0")) }

            val command =
                CreateVersionCommand(skillId = skillId.value, bumpType = "MAJOR", changelog = "Breaking change")
            val result = service.createVersion(command, authorId)

            assertEquals("2.0.0", result.version)
            verify { skillVersionRepository.save(any()) }
        }

        @Test
        fun `should_createVersion_when_minorBump`() {
            val skill = createTestSkill(version = SemanticVersion.FIRST_RELEASE)

            every { skillRepository.findById(skillId) } returns skill
            every {
                skillVersionRepository.existsBySkillIdAndVersion(skillId, SemanticVersion("1.1.0"))
            } returns false
            every { skillRepository.save(any()) } answers { firstArg() }
            every { skillVersionRepository.save(any()) } answers { createTestSkillVersion(SemanticVersion("1.1.0")) }

            val command = CreateVersionCommand(skillId = skillId.value, bumpType = "MINOR", changelog = "New feature")
            val result = service.createVersion(command, authorId)

            assertEquals("1.1.0", result.version)
        }

        @Test
        fun `should_createVersion_when_patchBump`() {
            val skill = createTestSkill(version = SemanticVersion.FIRST_RELEASE)

            every { skillRepository.findById(skillId) } returns skill
            every {
                skillVersionRepository.existsBySkillIdAndVersion(skillId, SemanticVersion("1.0.1"))
            } returns false
            every { skillRepository.save(any()) } answers { firstArg() }
            every { skillVersionRepository.save(any()) } answers { createTestSkillVersion(SemanticVersion("1.0.1")) }

            val command = CreateVersionCommand(skillId = skillId.value, bumpType = "PATCH", changelog = "Bug fix")
            val result = service.createVersion(command, authorId)

            assertEquals("1.0.1", result.version)
        }

        @Test
        fun `should_throw_when_notOwner`() {
            val skill = createTestSkill()
            val otherId = UUID.randomUUID()

            every { skillRepository.findById(skillId) } returns skill

            val command = CreateVersionCommand(skillId = skillId.value, bumpType = "PATCH")

            assertThrows<SkillPermissionDeniedException> {
                service.createVersion(command, otherId)
            }
        }

        @Test
        fun `should_throw_when_skillNotFound`() {
            every { skillRepository.findById(skillId) } returns null

            val command = CreateVersionCommand(skillId = skillId.value, bumpType = "MINOR")

            assertThrows<SkillNotFoundException> {
                service.createVersion(command, authorId)
            }
        }

        @Test
        fun `should_throw_when_versionAlreadyExists`() {
            val skill = createTestSkill(version = SemanticVersion.FIRST_RELEASE)

            every { skillRepository.findById(skillId) } returns skill
            every {
                skillVersionRepository.existsBySkillIdAndVersion(skillId, SemanticVersion("1.0.1"))
            } returns true

            val command = CreateVersionCommand(skillId = skillId.value, bumpType = "PATCH")

            assertThrows<VersionConflictException> {
                service.createVersion(command, authorId)
            }
        }

        @Test
        fun `should_throw_when_invalidBumpType`() {
            val skill = createTestSkill()

            every { skillRepository.findById(skillId) } returns skill

            val command = CreateVersionCommand(skillId = skillId.value, bumpType = "INVALID")

            assertThrows<BusinessException> {
                service.createVersion(command, authorId)
            }
        }

        @Test
        fun `should_saveChangelog_when_provided`() {
            val skill = createTestSkill(version = SemanticVersion.FIRST_RELEASE)

            every { skillRepository.findById(skillId) } returns skill
            every {
                skillVersionRepository.existsBySkillIdAndVersion(skillId, SemanticVersion("1.0.1"))
            } returns false
            every { skillRepository.save(any()) } answers { firstArg() }
            every { skillVersionRepository.save(any()) } answers {
                createTestSkillVersion(SemanticVersion("1.0.1"), changelog = "Fix important bug")
            }

            val command =
                CreateVersionCommand(
                    skillId = skillId.value,
                    bumpType = "PATCH",
                    changelog = "Fix important bug",
                )
            val result = service.createVersion(command, authorId)

            assertEquals("Fix important bug", result.changelog)
        }
    }

    private fun createTestSkill(
        status: SkillStatus = SkillStatus.DRAFT,
        version: SemanticVersion = SemanticVersion.INITIAL,
    ): Skill =
        Skill(
            id = skillId,
            authorId = authorId,
            title = "Test Skill",
            description = "A test skill description",
            status = status,
            version = version,
        )

    private fun createTestSkillVersion(
        version: SemanticVersion,
        changelog: String? = null,
    ): SkillVersion =
        SkillVersion(
            id = SkillVersionId(1L),
            skillId = skillId,
            version = version,
            content = "# SKILL.md content",
            changelog = changelog,
        )
}
