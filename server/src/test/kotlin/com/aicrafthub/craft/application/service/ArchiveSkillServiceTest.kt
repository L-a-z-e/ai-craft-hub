package com.aicrafthub.craft.application.service

import com.aicrafthub.craft.application.dto.skill.ArchiveSkillCommand
import com.aicrafthub.craft.application.port.outbound.component.SkillComponentRepository
import com.aicrafthub.craft.application.port.outbound.skill.SkillRepository
import com.aicrafthub.craft.application.service.skill.ArchiveSkillService
import com.aicrafthub.craft.domain.exception.InvalidSkillStateException
import com.aicrafthub.craft.domain.exception.SkillNotFoundException
import com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillStatus
import com.aicrafthub.craft.domain.model.skill.Skill
import com.aicrafthub.craft.domain.service.SkillDomainService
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
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("ArchiveSkillService")
class ArchiveSkillServiceTest {
    private val skillRepository = mockk<SkillRepository>()
    private val skillComponentRepository = mockk<SkillComponentRepository>()
    private val skillDomainService = mockk<SkillDomainService>()
    private lateinit var service: ArchiveSkillService

    private val authorId = UUID.randomUUID()
    private val skillId = SkillId.generate()

    @BeforeEach
    fun setUp() {
        service =
            ArchiveSkillService(
                skillRepository = skillRepository,
                skillComponentRepository = skillComponentRepository,
                skillDomainService = skillDomainService,
            )
    }

    @Nested
    @DisplayName("아카이브")
    inner class Archive {
        @Test
        fun `should_archive_when_publishedSkill`() {
            val skill = createTestSkill(status = SkillStatus.PUBLISHED)
            val skillSlot = slot<Skill>()

            every { skillRepository.findById(skillId) } returns skill
            every {
                skillDomainService.validateStatusTransition(SkillStatus.PUBLISHED, SkillStatus.ARCHIVED)
            } returns Unit
            every { skillRepository.save(capture(skillSlot)) } answers { skillSlot.captured }
            every { skillComponentRepository.findBySkillId(skillId) } returns emptyList()

            val result = service.archive(ArchiveSkillCommand(skillId.value), authorId)

            assertEquals(SkillStatus.ARCHIVED.name, result.status)
            verify { skillRepository.save(any()) }
        }

        @Test
        fun `should_throw_when_notOwner`() {
            val skill = createTestSkill(status = SkillStatus.PUBLISHED)
            val otherId = UUID.randomUUID()

            every { skillRepository.findById(skillId) } returns skill

            assertThrows<SkillPermissionDeniedException> {
                service.archive(ArchiveSkillCommand(skillId.value), otherId)
            }
        }

        @Test
        fun `should_throw_when_skillNotFound`() {
            every { skillRepository.findById(skillId) } returns null

            assertThrows<SkillNotFoundException> {
                service.archive(ArchiveSkillCommand(skillId.value), authorId)
            }
        }

        @Test
        fun `should_throw_when_invalidStateTransition`() {
            val skill = createTestSkill(status = SkillStatus.DRAFT)

            every { skillRepository.findById(skillId) } returns skill
            every {
                skillDomainService.validateStatusTransition(SkillStatus.DRAFT, SkillStatus.ARCHIVED)
            } throws InvalidSkillStateException(SkillStatus.DRAFT, SkillStatus.ARCHIVED)

            assertThrows<InvalidSkillStateException> {
                service.archive(ArchiveSkillCommand(skillId.value), authorId)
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
