package com.aicrafthub.craft.domain.model

import com.aicrafthub.craft.domain.model.shared.BumpType
import com.aicrafthub.craft.domain.model.shared.CategoryId
import com.aicrafthub.craft.domain.model.shared.QualityScore
import com.aicrafthub.craft.domain.model.shared.SemanticVersion
import com.aicrafthub.craft.domain.model.shared.SkillLicense
import com.aicrafthub.craft.domain.model.shared.SkillStatus
import com.aicrafthub.craft.domain.model.skill.Skill
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("Skill")
class SkillTest {
    private val authorId = UUID.randomUUID()

    @Nested
    @DisplayName("생성")
    inner class Create {
        @Test
        fun `should_create_when_validInput`() {
            val skill =
                Skill.create(
                    authorId = authorId,
                    title = "Test Skill",
                    description = "A test skill description",
                )

            assertEquals("Test Skill", skill.title)
            assertEquals("A test skill description", skill.description)
            assertEquals(authorId, skill.authorId)
        }

        @Test
        fun `should_setDraftStatus_when_created`() {
            val skill = createTestSkill()
            assertEquals(SkillStatus.DRAFT, skill.status)
        }

        @Test
        fun `should_setInitialVersion_when_created`() {
            val skill = createTestSkill()
            assertEquals(SemanticVersion.INITIAL, skill.version)
            assertEquals("0.1.0", skill.version.value)
        }
    }

    @Nested
    @DisplayName("상태 전이")
    inner class StatusTransition {
        @Test
        fun `should_publish_when_draft`() {
            val skill = createTestSkill()
            val published = skill.publish()
            assertEquals(SkillStatus.PUBLISHED, published.status)
        }

        @Test
        fun `should_archive_when_published`() {
            val skill = createTestSkill().publish()
            val archived = skill.archive()
            assertEquals(SkillStatus.ARCHIVED, archived.status)
        }

        @Test
        fun `should_revertToDraft_when_published`() {
            val skill = createTestSkill().publish()
            val draft = skill.revertToDraft()
            assertEquals(SkillStatus.DRAFT, draft.status)
        }

        @Test
        fun `should_revertToDraft_when_archived`() {
            val skill = createTestSkill().publish().archive()
            val draft = skill.revertToDraft()
            assertEquals(SkillStatus.DRAFT, draft.status)
        }
    }

    @Nested
    @DisplayName("메타데이터 수정")
    inner class UpdateMetadata {
        @Test
        fun `should_updateTitle_when_called`() {
            val skill = createTestSkill()
            val updated = skill.updateMetadata(title = "New Title")

            assertEquals("New Title", updated.title)
            assertEquals(skill.description, updated.description)
        }

        @Test
        fun `should_preserveImmutability_when_updated`() {
            val skill = createTestSkill()
            val updated = skill.updateMetadata(title = "New Title")

            assertNotEquals(updated.title, skill.title)
            assertEquals("Test Skill", skill.title)
            assertEquals("New Title", updated.title)
        }

        @Test
        fun `should_updateMultipleFields_when_called`() {
            val categoryId = CategoryId.generate()
            val skill = createTestSkill()
            val updated =
                skill.updateMetadata(
                    title = "Updated",
                    description = "Updated desc",
                    categoryId = categoryId,
                    tags = listOf("tag1", "tag2"),
                    license = SkillLicense.PAID_PERSONAL,
                )

            assertEquals("Updated", updated.title)
            assertEquals("Updated desc", updated.description)
            assertEquals(categoryId, updated.categoryId)
            assertEquals(listOf("tag1", "tag2"), updated.tags)
            assertEquals(SkillLicense.PAID_PERSONAL, updated.license)
        }
    }

    @Nested
    @DisplayName("버전 관리")
    inner class VersionManagement {
        @Test
        fun `should_bumpPatch_when_called`() {
            val skill = createTestSkill()
            val bumped = skill.bumpVersion(BumpType.PATCH)
            assertEquals("0.1.1", bumped.version.value)
        }

        @Test
        fun `should_bumpMinor_when_called`() {
            val skill = createTestSkill()
            val bumped = skill.bumpVersion(BumpType.MINOR)
            assertEquals("0.2.0", bumped.version.value)
        }

        @Test
        fun `should_bumpMajor_when_called`() {
            val skill = createTestSkill()
            val bumped = skill.bumpVersion(BumpType.MAJOR)
            assertEquals("1.0.0", bumped.version.value)
        }

        @Test
        fun `should_setFirstRelease_when_called`() {
            val skill = createTestSkill()
            val released = skill.setFirstReleaseVersion()
            assertEquals(SemanticVersion.FIRST_RELEASE, released.version)
            assertEquals("1.0.0", released.version.value)
        }
    }

    @Nested
    @DisplayName("SKILL.md 관리")
    inner class SkillMdManagement {
        @Test
        fun `should_updateSkillMd_when_called`() {
            val skill = createTestSkill()
            val updated = skill.updateSkillMd("# My Skill\nContent here")

            assertEquals("# My Skill\nContent here", updated.skillMd)
        }

        @Test
        fun `should_preserveNullSkillMd_when_created`() {
            val skill = createTestSkill()
            assertEquals(null, skill.skillMd)
        }
    }

    @Nested
    @DisplayName("품질 점수")
    inner class QualityScoreUpdate {
        @Test
        fun `should_updateQualityScore_when_called`() {
            val skill = createTestSkill()
            val score =
                QualityScore.of(
                    completeness = 0.8,
                    structure = 0.7,
                    clarity = 0.9,
                )
            val updated = skill.updateQualityScore(score)

            assertEquals(score, updated.qualityScore)
        }
    }

    private fun createTestSkill(): Skill =
        Skill.create(
            authorId = authorId,
            title = "Test Skill",
            description = "A test skill description",
        )
}
