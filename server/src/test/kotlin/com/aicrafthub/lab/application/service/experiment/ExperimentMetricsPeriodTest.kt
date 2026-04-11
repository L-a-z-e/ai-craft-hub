package com.aicrafthub.lab.application.service.experiment

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.lab.application.port.outbound.LabPurchaseInfoPort
import com.aicrafthub.lab.application.port.outbound.LabSkillInfoPort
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
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.time.Instant
import java.time.temporal.ChronoUnit
import java.util.UUID

@DisplayName("ExperimentService.getMetrics() — F46 기간 필터")
class ExperimentMetricsPeriodTest {
    private val experimentRepository = mockk<ExperimentRepository>()
    private val impressionRepository = mockk<ExperimentImpressionRepository>()
    private val skillInfoPort = mockk<LabSkillInfoPort>()
    private val purchaseInfoPort = mockk<LabPurchaseInfoPort>()
    private lateinit var service: ExperimentService

    private val creatorId: UUID = UUID.randomUUID()
    private val skillAId: UUID = UUID.randomUUID()
    private val skillBId: UUID = UUID.randomUUID()
    private val variantA =
        ExperimentVariant(id = VariantId.generate(), skillId = skillAId, variantLabel = "A", trafficPercentage = 50)
    private val variantB =
        ExperimentVariant(id = VariantId.generate(), skillId = skillBId, variantLabel = "B", trafficPercentage = 50)

    @BeforeEach
    fun setUp() {
        service =
            ExperimentService(
                experimentRepository = experimentRepository,
                impressionRepository = impressionRepository,
                skillInfoPort = skillInfoPort,
                purchaseInfoPort = purchaseInfoPort,
            )
        every { skillInfoPort.getSkillSummaries(any()) } returns emptyList()
    }

    @Nested
    @DisplayName("RUNNING 실험 — startedAt null 방어 (F46 Minor-2)")
    inner class StartedAtNullGuard {
        @Test
        fun `should_throw_when_running_experiment_has_null_startedAt`() {
            // RUNNING 상태인데 startedAt이 null인 도메인 불일치 상황
            val experiment =
                Experiment(
                    id = ExperimentId.generate(),
                    creatorId = creatorId,
                    name = "비정상 실험",
                    description = null,
                    status = ExperimentStatus.RUNNING,
                    variants = listOf(variantA, variantB),
                    startedAt = null, // 도메인 불일치: RUNNING인데 startedAt이 없음
                    endedAt = null,
                )
            every { experimentRepository.findById(experiment.id) } returns experiment

            val ex =
                assertThrows<BusinessException> {
                    service.getMetrics(experiment.id.value, creatorId)
                }
            // 메트릭 0 반환으로 은폐하지 않고 409 INVALID_EXPERIMENT_STATE를 던져야 한다
            assertEquals(LabErrorCode.INVALID_EXPERIMENT_STATE.code, ex.errorCode.code)
        }
    }

    @Nested
    @DisplayName("RUNNING 실험 메트릭 — 기간 내 데이터만 집계")
    inner class RunningExperiment {
        @Test
        fun `should_countOnlyInPeriod_when_experimentIsRunning`() {
            val startedAt = Instant.now().minus(2, ChronoUnit.DAYS)
            val experiment =
                Experiment(
                    id = ExperimentId.generate(),
                    creatorId = creatorId,
                    name = "기간 테스트 실험",
                    description = null,
                    status = ExperimentStatus.RUNNING,
                    variants = listOf(variantA, variantB),
                    startedAt = startedAt,
                    endedAt = null,
                )
            every { experimentRepository.findById(experiment.id) } returns experiment
            // 기간 내: A=10, B=5 임프레션
            every { impressionRepository.countByVariantIdInPeriod(variantA.id.value, any(), any()) } returns 10L
            every { impressionRepository.countByVariantIdInPeriod(variantB.id.value, any(), any()) } returns 5L
            // 기간 내: A=2, B=1 구매
            every { purchaseInfoPort.countBySkillIdInPeriod(skillAId, any(), any()) } returns 2L
            every { purchaseInfoPort.countBySkillIdInPeriod(skillBId, any(), any()) } returns 1L

            val result = service.getMetrics(experiment.id.value, creatorId)

            assertEquals(10L, result.variantA?.impressions)
            assertEquals(2L, result.variantA?.purchases)
            assertEquals(0.2, result.variantA?.conversionRate ?: 0.0, 0.001)
            assertEquals(5L, result.variantB?.impressions)
            assertEquals(1L, result.variantB?.purchases)

            // 기간 필터 메서드가 호출되었는지 검증
            verify(exactly = 1) { impressionRepository.countByVariantIdInPeriod(variantA.id.value, any(), any()) }
            verify(exactly = 1) { purchaseInfoPort.countBySkillIdInPeriod(skillAId, any(), any()) }
        }
    }

    @Nested
    @DisplayName("DRAFT/CANCELLED 실험 — 메트릭 null 반환")
    inner class InactiveExperiment {
        @Test
        fun `should_returnNullMetrics_when_experimentIsDraft`() {
            val experiment =
                Experiment(
                    id = ExperimentId.generate(),
                    creatorId = creatorId,
                    name = "Draft 실험",
                    description = null,
                    status = ExperimentStatus.DRAFT,
                    variants = listOf(variantA, variantB),
                )
            every { experimentRepository.findById(experiment.id) } returns experiment

            val result = service.getMetrics(experiment.id.value, creatorId)

            assertNull(result.variantA, "DRAFT 상태에서 variantA 메트릭은 null이어야 한다")
            assertNull(result.variantB, "DRAFT 상태에서 variantB 메트릭은 null이어야 한다")
            // 집계 쿼리 호출 없음
            verify(exactly = 0) { impressionRepository.countByVariantIdInPeriod(any(), any(), any()) }
            verify(exactly = 0) { purchaseInfoPort.countBySkillIdInPeriod(any(), any(), any()) }
        }

        @Test
        fun `should_returnNullMetrics_when_experimentIsCancelled`() {
            val experiment =
                Experiment(
                    id = ExperimentId.generate(),
                    creatorId = creatorId,
                    name = "취소 실험",
                    description = null,
                    status = ExperimentStatus.CANCELLED,
                    variants = listOf(variantA, variantB),
                    startedAt = Instant.now().minus(3, ChronoUnit.DAYS),
                    endedAt = Instant.now().minus(1, ChronoUnit.DAYS),
                )
            every { experimentRepository.findById(experiment.id) } returns experiment

            val result = service.getMetrics(experiment.id.value, creatorId)

            assertNull(result.variantA)
            assertNull(result.variantB)
        }
    }

    @Nested
    @DisplayName("COMPLETED 실험 메트릭 — 기간 내(startedAt~endedAt)만 집계")
    inner class CompletedExperiment {
        @Test
        fun `should_useStartedAtAndEndedAt_when_experimentIsCompleted`() {
            val startedAt = Instant.now().minus(5, ChronoUnit.DAYS)
            val endedAt = Instant.now().minus(1, ChronoUnit.DAYS)
            val experiment =
                Experiment(
                    id = ExperimentId.generate(),
                    creatorId = creatorId,
                    name = "완료 실험",
                    description = null,
                    status = ExperimentStatus.COMPLETED,
                    variants = listOf(variantA, variantB),
                    startedAt = startedAt,
                    endedAt = endedAt,
                )
            every { experimentRepository.findById(experiment.id) } returns experiment
            every { impressionRepository.countByVariantIdInPeriod(variantA.id.value, startedAt, endedAt) } returns 100L
            every { impressionRepository.countByVariantIdInPeriod(variantB.id.value, startedAt, endedAt) } returns 80L
            every { purchaseInfoPort.countBySkillIdInPeriod(skillAId, startedAt, endedAt) } returns 20L
            every { purchaseInfoPort.countBySkillIdInPeriod(skillBId, startedAt, endedAt) } returns 10L

            val result = service.getMetrics(experiment.id.value, creatorId)

            assertEquals(100L, result.variantA?.impressions)
            assertEquals(20L, result.variantA?.purchases)
            // startedAt/endedAt 정확히 전달되었는지 검증
            verify { impressionRepository.countByVariantIdInPeriod(variantA.id.value, startedAt, endedAt) }
            verify { purchaseInfoPort.countBySkillIdInPeriod(skillAId, startedAt, endedAt) }
        }
    }
}
