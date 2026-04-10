package com.aicrafthub.craft.application.service

import com.aicrafthub.craft.application.dto.skill.PublishSkillCommand
import com.aicrafthub.craft.application.port.outbound.component.SkillComponentRepository
import com.aicrafthub.craft.application.port.outbound.skill.SkillRepository
import com.aicrafthub.craft.application.port.outbound.version.SkillVersionRepository
import com.aicrafthub.craft.application.service.skill.PublishSkillService
import com.aicrafthub.craft.domain.exception.InvalidSkillStateException
import com.aicrafthub.craft.domain.exception.PublishRequirementException
import com.aicrafthub.craft.domain.exception.SkillNotFoundException
import com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException
import com.aicrafthub.craft.domain.model.component.SkillComponent
import com.aicrafthub.craft.domain.model.shared.ComponentType
import com.aicrafthub.craft.domain.model.shared.QualityScore
import com.aicrafthub.craft.domain.model.shared.SemanticVersion
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillStatus
import com.aicrafthub.craft.domain.model.skill.Skill
import com.aicrafthub.craft.domain.model.version.SkillVersion
import com.aicrafthub.craft.domain.service.QualityValidationService
import com.aicrafthub.craft.domain.service.SkillDomainService
import io.mockk.CapturingSlot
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
import org.springframework.context.ApplicationEventPublisher
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("PublishSkillService")
class PublishSkillServiceTest {
    private val skillRepository = mockk<SkillRepository>()
    private val skillComponentRepository = mockk<SkillComponentRepository>()
    private val skillVersionRepository = mockk<SkillVersionRepository>()
    private val skillDomainService = mockk<SkillDomainService>()
    private val qualityValidationService = mockk<QualityValidationService>()
    private val eventPublisher = mockk<ApplicationEventPublisher>()
    private lateinit var service: PublishSkillService

    private val authorId = UUID.randomUUID()
    private val skillId = SkillId.generate()

    @BeforeEach
    fun setUp() {
        service =
            PublishSkillService(
                skillRepository = skillRepository,
                skillComponentRepository = skillComponentRepository,
                skillVersionRepository = skillVersionRepository,
                skillDomainService = skillDomainService,
                qualityValidationService = qualityValidationService,
                eventPublisher = eventPublisher,
            )
    }

    @Nested
    @DisplayName("게시")
    inner class Publish {
        @Test
        fun `should_publish_when_draftWithRequirements`() {
            val skill = createTestSkill()
            val components = listOf(createPromptComponent())
            val qualityScore = QualityScore.of(0.8, 0.7, 0.9)
            val skillSlot = slot<Skill>()

            setupMocksForPublish(skill, components, qualityScore, skillSlot)

            val result = service.publish(PublishSkillCommand(skillId.value), authorId)

            assertEquals(SkillStatus.PUBLISHED.name, result.status)
            verify { skillRepository.save(capture(skillSlot)) }
        }

        @Test
        fun `should_setFirstRelease_when_initialVersion`() {
            val skill = createTestSkill() // version: 0.1.0
            val components = listOf(createPromptComponent())
            val qualityScore = QualityScore.of(0.8, 0.7, 0.9)
            val skillSlot = slot<Skill>()

            setupMocksForPublish(skill, components, qualityScore, skillSlot)

            service.publish(PublishSkillCommand(skillId.value), authorId)

            val savedSkill = skillSlot.captured
            assertEquals("1.0.0", savedSkill.version.value)
        }

        @Test
        fun `should_bumpPatch_when_alreadyPublishedBefore`() {
            // 이미 게시 경험이 있는 스킬 (1.0.0 -> DRAFT로 되돌린 상태)
            val skill = createTestSkill(version = SemanticVersion.of("1.0.0"))
            val components = listOf(createPromptComponent())
            val qualityScore = QualityScore.of(0.8, 0.7, 0.9)
            val skillSlot = slot<Skill>()

            setupMocksForPublish(skill, components, qualityScore, skillSlot)

            service.publish(PublishSkillCommand(skillId.value), authorId)

            val savedSkill = skillSlot.captured
            assertEquals("1.0.1", savedSkill.version.value)
        }

        @Test
        fun `should_createVersionSnapshot_when_published`() {
            val skill = createTestSkill()
            val components = listOf(createPromptComponent())
            val qualityScore = QualityScore.of(0.8, 0.7, 0.9)
            val versionSlot = slot<SkillVersion>()

            setupMocksForPublish(skill, components, qualityScore)
            every { skillVersionRepository.save(capture(versionSlot)) } answers { versionSlot.captured }

            service.publish(PublishSkillCommand(skillId.value), authorId)

            verify { skillVersionRepository.save(any()) }
            assertEquals(skillId, versionSlot.captured.skillId)
        }

        @Test
        fun `should_throw_when_notOwner`() {
            val skill = createTestSkill()
            val otherId = UUID.randomUUID()

            every { skillRepository.findById(skillId) } returns skill

            assertThrows<SkillPermissionDeniedException> {
                service.publish(PublishSkillCommand(skillId.value), otherId)
            }
        }

        @Test
        fun `should_throw_when_skillNotFound`() {
            every { skillRepository.findById(skillId) } returns null

            assertThrows<SkillNotFoundException> {
                service.publish(PublishSkillCommand(skillId.value), authorId)
            }
        }

        @Test
        fun `should_throw_when_invalidStateTransition`() {
            val skill = createTestSkill(status = SkillStatus.PUBLISHED)
            val components = listOf(createPromptComponent())

            every { skillRepository.findById(skillId) } returns skill
            every { skillComponentRepository.findBySkillId(skillId) } returns components
            every {
                skillDomainService.validateStatusTransition(SkillStatus.PUBLISHED, SkillStatus.PUBLISHED)
            } throws InvalidSkillStateException(SkillStatus.PUBLISHED, SkillStatus.PUBLISHED)

            assertThrows<InvalidSkillStateException> {
                service.publish(PublishSkillCommand(skillId.value), authorId)
            }
        }

        @Test
        fun `should_throw_when_publishRequirementsNotMet`() {
            val skill = createTestSkill(title = "")
            val components = emptyList<SkillComponent>()

            every { skillRepository.findById(skillId) } returns skill
            every { skillComponentRepository.findBySkillId(skillId) } returns components
            every {
                skillDomainService.validateStatusTransition(SkillStatus.DRAFT, SkillStatus.PUBLISHED)
            } returns Unit
            every {
                skillDomainService.validatePublishRequirements(skill, components)
            } throws PublishRequirementException(listOf("제목", "Prompt 컴포넌트"))

            assertThrows<PublishRequirementException> {
                service.publish(PublishSkillCommand(skillId.value), authorId)
            }
        }
    }

    private fun setupMocksForPublish(
        skill: Skill,
        components: List<SkillComponent>,
        qualityScore: QualityScore,
        skillSlot: CapturingSlot<Skill>? = null,
    ) {
        every { skillRepository.findById(skillId) } returns skill
        every { skillComponentRepository.findBySkillId(skillId) } returns components
        every {
            skillDomainService.validateStatusTransition(skill.status, SkillStatus.PUBLISHED)
        } returns Unit
        every {
            skillDomainService.validatePublishRequirements(skill, components)
        } returns Unit
        every {
            qualityValidationService.validateBasicQuality(skill, components)
        } returns qualityScore

        if (skillSlot != null) {
            every { skillRepository.save(capture(skillSlot)) } answers { skillSlot.captured }
        } else {
            every { skillRepository.save(any()) } answers { firstArg() }
        }
        every { skillVersionRepository.save(any()) } answers { firstArg() }
        justRun { eventPublisher.publishEvent(any<Any>()) }
    }

    private fun createTestSkill(
        title: String = "Test Skill",
        description: String = "A test skill description",
        status: SkillStatus = SkillStatus.DRAFT,
        version: SemanticVersion = SemanticVersion.INITIAL,
    ): Skill =
        Skill(
            id = skillId,
            authorId = authorId,
            title = title,
            description = description,
            version = version,
            status = status,
        )

    private fun createPromptComponent(): SkillComponent =
        SkillComponent.create(
            skillId = skillId,
            type = ComponentType.PROMPT,
            content = "You are a helpful assistant.",
        )
}
