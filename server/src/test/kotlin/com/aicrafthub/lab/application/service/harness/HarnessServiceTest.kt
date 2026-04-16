package com.aicrafthub.lab.application.service.harness

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.lab.application.port.outbound.LabSkillInfoPort
import com.aicrafthub.lab.application.port.outbound.LabSkillSummary
import com.aicrafthub.lab.application.port.outbound.LabUserInfoPort
import com.aicrafthub.lab.application.port.outbound.harness.HarnessRepository
import com.aicrafthub.lab.domain.model.harness.Harness
import com.aicrafthub.lab.domain.model.harness.HarnessId
import com.aicrafthub.lab.domain.model.harness.HarnessSkillBinding
import com.aicrafthub.lab.domain.model.harness.HarnessStatus
import com.aicrafthub.lab.domain.model.shared.LabErrorCode
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertFalse
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID

@DisplayName("HarnessService — 하네스 CRUD + 발행/삭제")
class HarnessServiceTest {
    private val harnessRepository = mockk<HarnessRepository>()
    private val skillInfoPort = mockk<LabSkillInfoPort>()
    private val userInfoPort = mockk<LabUserInfoPort>()
    private lateinit var service: HarnessService

    private val creatorId: UUID = UUID.randomUUID()
    private val otherId: UUID = UUID.randomUUID()

    @BeforeEach
    fun setUp() {
        service =
            HarnessService(
                harnessRepository = harnessRepository,
                skillInfoPort = skillInfoPort,
                userInfoPort = userInfoPort,
            )
        every { userInfoPort.getNickname(creatorId) } returns "테스터"
        every { userInfoPort.getNickname(otherId) } returns "타인"
        every { userInfoPort.getNicknames(any()) } returns emptyMap()
    }

    // --- 공통 팩토리 ---

    private fun draftHarness(skills: List<HarnessSkillBinding> = emptyList()): Harness =
        Harness(
            id = HarnessId.generate(),
            creatorId = creatorId,
            name = "테스트 Harness",
            description = "설명",
            status = HarnessStatus.DRAFT,
            skills = skills,
        )

    private fun publishedHarness(): Harness =
        Harness(
            id = HarnessId.generate(),
            creatorId = creatorId,
            name = "발행된 Harness",
            description = null,
            isPublic = true,
            status = HarnessStatus.PUBLISHED,
        )

    private fun skillBinding(skillId: UUID = UUID.randomUUID()): HarnessSkillBinding =
        HarnessSkillBinding(skillId = skillId, orderIndex = 0, configuration = emptyMap())

    // --- 생성 ---

    @Nested
    @DisplayName("create()")
    inner class Create {
        @Test
        fun `should_returnHarnessResult_when_validInput`() {
            val savedSlot = slot<Harness>()
            every { harnessRepository.save(capture(savedSlot)) } answers { firstArg() }

            val result = service.create("새 Harness", "설명", creatorId)

            assertEquals("새 Harness", result.name)
            assertEquals("DRAFT", result.status)
            assertEquals(creatorId, result.creatorId)
            assertFalse(result.isPublic)
            verify(exactly = 1) { harnessRepository.save(any()) }
        }
    }

    // --- 수정 ---

    @Nested
    @DisplayName("update()")
    inner class Update {
        @Test
        fun `should_updateNameAndDescription_when_owner`() {
            val harness = draftHarness()
            every { harnessRepository.findById(HarnessId(harness.id.value)) } returns harness
            val savedSlot = slot<Harness>()
            every { harnessRepository.save(capture(savedSlot)) } answers { firstArg() }

            val result = service.update(harness.id.value, "수정된 이름", "수정된 설명", creatorId)

            assertEquals("수정된 이름", result.name)
            assertEquals("수정된 설명", result.description)
        }

        @Test
        fun `should_throwPermissionDenied_when_nonOwnerUpdates`() {
            val harness = draftHarness()
            every { harnessRepository.findById(HarnessId(harness.id.value)) } returns harness

            val ex =
                assertThrows<BusinessException> {
                    service.update(harness.id.value, "수정", null, otherId)
                }
            assertEquals(LabErrorCode.HARNESS_PERMISSION_DENIED, ex.errorCode)
        }
    }

    // --- 스킬 추가 ---

    @Nested
    @DisplayName("addSkill()")
    inner class AddSkill {
        @Test
        fun `should_addSkillToHarness_when_publishedSkillExists`() {
            val skillId = UUID.randomUUID()
            val harness = draftHarness()
            every { harnessRepository.findById(HarnessId(harness.id.value)) } returns harness
            every { skillInfoPort.existsPublished(skillId) } returns true
            every { skillInfoPort.getSkillSummaries(any()) } returns
                listOf(
                    LabSkillSummary(skillId, "스킬 A", "설명", emptyList(), null),
                )
            val savedSlot = slot<Harness>()
            every { harnessRepository.save(capture(savedSlot)) } answers { firstArg() }

            val result = service.addSkill(harness.id.value, skillId, 0, emptyMap(), creatorId)

            assertEquals(1, result.skills.size)
            assertEquals(skillId, result.skills[0].skillId)
        }

        @Test
        fun `should_throwSkillNotFound_when_skillNotPublished`() {
            val skillId = UUID.randomUUID()
            val harness = draftHarness()
            every { harnessRepository.findById(HarnessId(harness.id.value)) } returns harness
            every { skillInfoPort.existsPublished(skillId) } returns false

            val ex =
                assertThrows<BusinessException> {
                    service.addSkill(harness.id.value, skillId, 0, emptyMap(), creatorId)
                }
            assertEquals(LabErrorCode.SKILL_NOT_FOUND, ex.errorCode)
        }

        @Test
        fun `should_throwDuplicateSkill_when_sameskillAddedTwice`() {
            val skillId = UUID.randomUUID()
            val harness = draftHarness(skills = listOf(skillBinding(skillId)))
            every { harnessRepository.findById(HarnessId(harness.id.value)) } returns harness

            val ex =
                assertThrows<BusinessException> {
                    service.addSkill(harness.id.value, skillId, 1, emptyMap(), creatorId)
                }
            assertEquals(LabErrorCode.DUPLICATE_HARNESS_SKILL, ex.errorCode)
        }

        @Test
        fun `should_throwSkillLimit_when_tenSkillsAlreadyAdded`() {
            val skills = (1..10).map { skillBinding() }
            val harness = draftHarness(skills = skills)
            every { harnessRepository.findById(HarnessId(harness.id.value)) } returns harness

            val ex =
                assertThrows<BusinessException> {
                    service.addSkill(harness.id.value, UUID.randomUUID(), 10, emptyMap(), creatorId)
                }
            assertEquals(LabErrorCode.HARNESS_SKILL_LIMIT, ex.errorCode)
        }
    }

    // --- 스킬 제거 ---

    @Nested
    @DisplayName("removeSkill()")
    inner class RemoveSkill {
        @Test
        fun `should_removeSkill_when_ownerRemoves`() {
            val skillId = UUID.randomUUID()
            val harness = draftHarness(skills = listOf(skillBinding(skillId)))
            every { harnessRepository.findById(HarnessId(harness.id.value)) } returns harness
            every { skillInfoPort.getSkillSummaries(any()) } returns emptyList()
            val savedSlot = slot<Harness>()
            every { harnessRepository.save(capture(savedSlot)) } answers { firstArg() }

            val result = service.removeSkill(harness.id.value, skillId, creatorId)

            assertTrue(result.skills.isEmpty())
        }
    }

    // --- 발행 ---

    @Nested
    @DisplayName("publish()")
    inner class Publish {
        @Test
        fun `should_publishHarness_when_draftWithSkills`() {
            val harness = draftHarness(skills = listOf(skillBinding()))
            every { harnessRepository.findById(HarnessId(harness.id.value)) } returns harness
            val savedSlot = slot<Harness>()
            every { harnessRepository.save(capture(savedSlot)) } answers { firstArg() }

            val result = service.publish(harness.id.value, creatorId)

            assertEquals("PUBLISHED", result.status)
            assertTrue(result.isPublic)
        }

        @Test
        fun `should_throwPublishRequirementNotMet_when_noSkills`() {
            val harness = draftHarness()
            every { harnessRepository.findById(HarnessId(harness.id.value)) } returns harness

            val ex =
                assertThrows<BusinessException> {
                    service.publish(harness.id.value, creatorId)
                }
            assertEquals(LabErrorCode.PUBLISH_REQUIREMENT_NOT_MET, ex.errorCode)
        }

        @Test
        fun `should_throwInvalidState_when_alreadyPublished`() {
            val harness = publishedHarness()
            every { harnessRepository.findById(HarnessId(harness.id.value)) } returns harness

            val ex =
                assertThrows<BusinessException> {
                    service.publish(harness.id.value, creatorId)
                }
            assertEquals(LabErrorCode.INVALID_HARNESS_STATE, ex.errorCode)
        }
    }

    // --- 삭제 ---

    @Nested
    @DisplayName("delete()")
    inner class Delete {
        @Test
        fun `should_deleteHarness_when_draftAndOwner`() {
            val harness = draftHarness()
            every { harnessRepository.findById(HarnessId(harness.id.value)) } returns harness
            every { harnessRepository.delete(HarnessId(harness.id.value)) } returns Unit

            service.delete(harness.id.value, creatorId)

            verify(exactly = 1) { harnessRepository.delete(HarnessId(harness.id.value)) }
        }

        @Test
        fun `should_throwInvalidState_when_deletePublishedHarness`() {
            val harness = publishedHarness()
            every { harnessRepository.findById(HarnessId(harness.id.value)) } returns harness

            val ex =
                assertThrows<BusinessException> {
                    service.delete(harness.id.value, creatorId)
                }
            assertEquals(LabErrorCode.INVALID_HARNESS_STATE, ex.errorCode)
        }
    }

    // --- 조회 ---

    @Nested
    @DisplayName("getById()")
    inner class GetById {
        @Test
        fun `should_returnHarness_when_ownerQueriesDraft`() {
            val harness = draftHarness()
            every { harnessRepository.findById(HarnessId(harness.id.value)) } returns harness
            every { skillInfoPort.getSkillSummaries(any()) } returns emptyList()

            val result = service.getById(harness.id.value, creatorId)

            assertEquals(harness.id.value, result.id)
            assertEquals("DRAFT", result.status)
        }

        @Test
        fun `should_throwNotFound_when_nonOwnerQueriesDraft`() {
            val harness = draftHarness()
            every { harnessRepository.findById(HarnessId(harness.id.value)) } returns harness

            val ex =
                assertThrows<BusinessException> {
                    service.getById(harness.id.value, otherId)
                }
            assertEquals(LabErrorCode.HARNESS_NOT_FOUND, ex.errorCode)
        }

        @Test
        fun `should_returnHarness_when_guestQueriesPublished`() {
            val harness = publishedHarness()
            every { harnessRepository.findById(HarnessId(harness.id.value)) } returns harness
            every { skillInfoPort.getSkillSummaries(any()) } returns emptyList()

            val result = service.getById(harness.id.value, null)

            assertEquals("PUBLISHED", result.status)
        }
    }
}
