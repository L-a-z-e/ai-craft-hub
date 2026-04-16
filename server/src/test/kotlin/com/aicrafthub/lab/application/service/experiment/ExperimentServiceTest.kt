package com.aicrafthub.lab.application.service.experiment

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.CommonErrorCode
import com.aicrafthub.lab.application.port.outbound.LabPurchaseInfoPort
import com.aicrafthub.lab.application.port.outbound.LabSkillInfoPort
import com.aicrafthub.lab.application.port.outbound.LabSkillSummary
import com.aicrafthub.lab.application.port.outbound.experiment.ExperimentImpressionRepository
import com.aicrafthub.lab.application.port.outbound.experiment.ExperimentRepository
import com.aicrafthub.lab.domain.model.experiment.Experiment
import com.aicrafthub.lab.domain.model.experiment.ExperimentId
import com.aicrafthub.lab.domain.model.experiment.ExperimentStatus
import com.aicrafthub.lab.domain.model.experiment.ExperimentVariant
import com.aicrafthub.lab.domain.model.experiment.VariantId
import com.aicrafthub.lab.domain.model.shared.LabErrorCode
import io.mockk.every
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.util.UUID

@DisplayName("ExperimentService — 실험 CRUD + 상태전이")
class ExperimentServiceTest {
    private val experimentRepository = mockk<ExperimentRepository>()
    private val impressionRepository = mockk<ExperimentImpressionRepository>()
    private val skillInfoPort = mockk<LabSkillInfoPort>()
    private val purchaseInfoPort = mockk<LabPurchaseInfoPort>()
    private lateinit var service: ExperimentService

    private val creatorId: UUID = UUID.randomUUID()
    private val otherId: UUID = UUID.randomUUID()
    private val skillAId: UUID = UUID.randomUUID()
    private val skillBId: UUID = UUID.randomUUID()

    @BeforeEach
    fun setUp() {
        service =
            ExperimentService(
                experimentRepository = experimentRepository,
                impressionRepository = impressionRepository,
                skillInfoPort = skillInfoPort,
                purchaseInfoPort = purchaseInfoPort,
            )
        every { skillInfoPort.getSkillSummaries(any()) } returns
            listOf(
                LabSkillSummary(skillAId, "스킬 A", "설명A", emptyList(), null),
                LabSkillSummary(skillBId, "스킬 B", "설명B", emptyList(), null),
            )
    }

    // --- 공통 팩토리 ---

    private fun draftExperiment(): Experiment {
        val variantA = ExperimentVariant(VariantId.generate(), skillAId, "A", 50)
        val variantB = ExperimentVariant(VariantId.generate(), skillBId, "B", 50)
        return Experiment(
            id = ExperimentId.generate(),
            creatorId = creatorId,
            name = "테스트 실험",
            description = null,
            status = ExperimentStatus.DRAFT,
            variants = listOf(variantA, variantB),
        )
    }

    private fun runningExperiment(): Experiment {
        val variantA = ExperimentVariant(VariantId.generate(), skillAId, "A", 50)
        val variantB = ExperimentVariant(VariantId.generate(), skillBId, "B", 50)
        return Experiment(
            id = ExperimentId.generate(),
            creatorId = creatorId,
            name = "진행중 실험",
            description = null,
            status = ExperimentStatus.RUNNING,
            variants = listOf(variantA, variantB),
            startedAt = Instant.now(),
        )
    }

    // --- 생성 ---

    @Nested
    @DisplayName("create()")
    inner class Create {
        @Test
        fun `should_createExperiment_when_twoDistinctPublishedSkills`() {
            every { skillInfoPort.existsPublished(skillAId) } returns true
            every { skillInfoPort.existsPublished(skillBId) } returns true
            val savedSlot = slot<Experiment>()
            every { experimentRepository.save(capture(savedSlot)) } answers { firstArg() }

            val result = service.create("실험명", null, skillAId, skillBId, 50, creatorId)

            assertEquals("실험명", result.name)
            assertEquals("DRAFT", result.status)
            assertEquals(2, result.variants.size)
            val labelA = result.variants.first { it.variantLabel == "A" }
            assertEquals(50, labelA.trafficPercentage)
        }

        @Test
        fun `should_throwInvalidInput_when_sameSkillIdForBothVariants`() {
            val ex =
                assertThrows<BusinessException> {
                    service.create("실험명", null, skillAId, skillAId, 50, creatorId)
                }
            assertEquals(CommonErrorCode.INVALID_INPUT, ex.errorCode)
        }

        @Test
        fun `should_throwSkillNotFound_when_skillNotPublished`() {
            every { skillInfoPort.existsPublished(skillAId) } returns false
            every { skillInfoPort.existsPublished(skillBId) } returns true

            val ex =
                assertThrows<BusinessException> {
                    service.create("실험명", null, skillAId, skillBId, 50, creatorId)
                }
            assertEquals(LabErrorCode.SKILL_NOT_FOUND, ex.errorCode)
        }
    }

    // --- 시작 ---

    @Nested
    @DisplayName("start()")
    inner class Start {
        @Test
        fun `should_startExperiment_when_draftWithTwoVariants`() {
            val experiment = draftExperiment()
            every { experimentRepository.findById(experiment.id) } returns experiment
            val savedSlot = slot<Experiment>()
            every { experimentRepository.save(capture(savedSlot)) } answers { firstArg() }

            val result = service.start(experiment.id.value, creatorId)

            assertEquals("RUNNING", result.status)
            assertNotNull(result.startedAt)
        }

        @Test
        fun `should_throwInvalidState_when_startRunningExperiment`() {
            val experiment = runningExperiment()
            every { experimentRepository.findById(experiment.id) } returns experiment

            val ex =
                assertThrows<BusinessException> {
                    service.start(experiment.id.value, creatorId)
                }
            assertEquals(LabErrorCode.INVALID_EXPERIMENT_STATE, ex.errorCode)
        }
    }

    // --- 완료 ---

    @Nested
    @DisplayName("complete()")
    inner class Complete {
        @Test
        fun `should_completeExperiment_when_runningAndValidWinner`() {
            val experiment = runningExperiment()
            val winnerVariantId =
                experiment.variants
                    .first { it.variantLabel == "A" }
                    .id.value
            every { experimentRepository.findById(experiment.id) } returns experiment
            val savedSlot = slot<Experiment>()
            every { experimentRepository.save(capture(savedSlot)) } answers { firstArg() }

            val result = service.complete(experiment.id.value, winnerVariantId, creatorId)

            assertEquals("COMPLETED", result.status)
            assertEquals(winnerVariantId, result.winnerVariantId)
        }

        @Test
        fun `should_throwInvalidInput_when_winnerVariantIdNotInExperiment`() {
            val experiment = runningExperiment()
            every { experimentRepository.findById(experiment.id) } returns experiment

            val ex =
                assertThrows<BusinessException> {
                    service.complete(experiment.id.value, UUID.randomUUID(), creatorId)
                }
            assertEquals(CommonErrorCode.INVALID_INPUT, ex.errorCode)
        }

        @Test
        fun `should_throwInvalidState_when_completeDraftExperiment`() {
            val experiment = draftExperiment()
            every { experimentRepository.findById(experiment.id) } returns experiment

            val ex =
                assertThrows<BusinessException> {
                    service.complete(
                        experiment.id.value,
                        experiment.variants
                            .first()
                            .id.value,
                        creatorId,
                    )
                }
            assertEquals(LabErrorCode.INVALID_EXPERIMENT_STATE, ex.errorCode)
        }
    }

    // --- 취소 ---

    @Nested
    @DisplayName("cancel()")
    inner class Cancel {
        @Test
        fun `should_cancelExperiment_when_running`() {
            val experiment = runningExperiment()
            every { experimentRepository.findById(experiment.id) } returns experiment
            val savedSlot = slot<Experiment>()
            every { experimentRepository.save(capture(savedSlot)) } answers { firstArg() }

            val result = service.cancel(experiment.id.value, creatorId)

            assertEquals("CANCELLED", result.status)
        }

        @Test
        fun `should_cancelExperiment_when_draft`() {
            val experiment = draftExperiment()
            every { experimentRepository.findById(experiment.id) } returns experiment
            val savedSlot = slot<Experiment>()
            every { experimentRepository.save(capture(savedSlot)) } answers { firstArg() }

            val result = service.cancel(experiment.id.value, creatorId)

            assertEquals("CANCELLED", result.status)
        }

        @Test
        fun `should_throwPermissionDenied_when_nonOwnerCancels`() {
            val experiment = runningExperiment()
            every { experimentRepository.findById(experiment.id) } returns experiment

            val ex =
                assertThrows<BusinessException> {
                    service.cancel(experiment.id.value, otherId)
                }
            assertEquals(LabErrorCode.EXPERIMENT_PERMISSION_DENIED, ex.errorCode)
        }
    }

    // --- 소유권 ---

    @Nested
    @DisplayName("소유권 검증")
    inner class Ownership {
        @Test
        fun `should_throwNotFound_when_experimentDoesNotExist`() {
            val nonExistentId = UUID.randomUUID()
            every { experimentRepository.findById(ExperimentId(nonExistentId)) } returns null

            val ex =
                assertThrows<BusinessException> {
                    service.getById(nonExistentId, creatorId)
                }
            assertEquals(LabErrorCode.EXPERIMENT_NOT_FOUND, ex.errorCode)
        }

        @Test
        fun `should_throwPermissionDenied_when_nonOwnerGetsById`() {
            val experiment = draftExperiment()
            every { experimentRepository.findById(experiment.id) } returns experiment

            val ex =
                assertThrows<BusinessException> {
                    service.getById(experiment.id.value, otherId)
                }
            assertEquals(LabErrorCode.EXPERIMENT_PERMISSION_DENIED, ex.errorCode)
        }
    }

    // --- 변형 배정 ---

    @Nested
    @DisplayName("assignVariant()")
    inner class AssignVariant {
        @Test
        fun `should_returnSameVariant_when_userAlreadyAssigned`() {
            val experiment = runningExperiment()
            val existingVariantId =
                experiment.variants
                    .first { it.variantLabel == "A" }
                    .id.value
            every { experimentRepository.findById(ExperimentId(experiment.id.value)) } returns experiment
            every { impressionRepository.findVariantIdByExperimentAndUser(experiment.id.value, any()) } returns
                existingVariantId

            val result = service.assignVariant(experiment.id.value, creatorId)

            assertEquals(existingVariantId, result.variantId)
            assertEquals("A", result.variantLabel)
            verify(exactly = 0) { impressionRepository.save(any(), any(), any()) }
        }
    }
}
