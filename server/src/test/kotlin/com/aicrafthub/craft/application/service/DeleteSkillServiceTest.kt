package com.aicrafthub.craft.application.service

import com.aicrafthub.craft.application.port.outbound.component.SkillComponentRepository
import com.aicrafthub.craft.application.port.outbound.skill.SkillRepository
import com.aicrafthub.craft.application.service.skill.DeleteSkillService
import com.aicrafthub.craft.domain.exception.InvalidSkillStateException
import com.aicrafthub.craft.domain.exception.SkillNotFoundException
import com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillStatus
import com.aicrafthub.craft.domain.model.skill.Skill
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("DeleteSkillService")
class DeleteSkillServiceTest {
    private val skillRepository = mockk<SkillRepository>()
    private val skillComponentRepository = mockk<SkillComponentRepository>()
    private lateinit var service: DeleteSkillService

    private val authorId = UUID.randomUUID()
    private val skillId = SkillId.generate()

    @BeforeEach
    fun setUp() {
        service =
            DeleteSkillService(
                skillRepository = skillRepository,
                skillComponentRepository = skillComponentRepository,
            )
    }

    @Nested
    @DisplayName("스킬 삭제")
    inner class Delete {
        @Test
        fun `should_delete_when_draftSkill`() {
            val skill = createTestSkill(status = SkillStatus.DRAFT)

            every { skillRepository.findById(skillId) } returns skill
            justRun { skillComponentRepository.deleteBySkillId(skillId) }
            justRun { skillRepository.delete(skillId) }

            service.delete(skillId.value, authorId)

            verify { skillComponentRepository.deleteBySkillId(skillId) }
            verify { skillRepository.delete(skillId) }
        }

        @Test
        fun `should_throw_when_notOwner`() {
            val skill = createTestSkill(status = SkillStatus.DRAFT)
            val otherId = UUID.randomUUID()

            every { skillRepository.findById(skillId) } returns skill

            assertThrows<SkillPermissionDeniedException> {
                service.delete(skillId.value, otherId)
            }
        }

        @Test
        fun `should_throw_when_skillNotFound`() {
            every { skillRepository.findById(skillId) } returns null

            assertThrows<SkillNotFoundException> {
                service.delete(skillId.value, authorId)
            }
        }

        @Test
        fun `should_throw_when_publishedSkill`() {
            val skill = createTestSkill(status = SkillStatus.PUBLISHED)

            every { skillRepository.findById(skillId) } returns skill

            assertThrows<InvalidSkillStateException> {
                service.delete(skillId.value, authorId)
            }
        }

        @Test
        fun `should_throw_when_archivedSkill`() {
            val skill = createTestSkill(status = SkillStatus.ARCHIVED)

            every { skillRepository.findById(skillId) } returns skill

            assertThrows<InvalidSkillStateException> {
                service.delete(skillId.value, authorId)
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
