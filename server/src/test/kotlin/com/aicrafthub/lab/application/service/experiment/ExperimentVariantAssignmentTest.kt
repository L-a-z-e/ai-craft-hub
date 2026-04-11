package com.aicrafthub.lab.application.service.experiment

import com.aicrafthub.lab.application.port.outbound.LabPurchaseInfoPort
import com.aicrafthub.lab.application.port.outbound.LabSkillInfoPort
import com.aicrafthub.lab.application.port.outbound.experiment.ExperimentImpressionRepository
import com.aicrafthub.lab.application.port.outbound.experiment.ExperimentRepository
import com.aicrafthub.lab.domain.model.experiment.Experiment
import com.aicrafthub.lab.domain.model.experiment.ExperimentId
import com.aicrafthub.lab.domain.model.experiment.ExperimentStatus
import com.aicrafthub.lab.domain.model.experiment.ExperimentVariant
import com.aicrafthub.lab.domain.model.experiment.VariantId
import io.mockk.every
import io.mockk.mockk
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

@DisplayName("ExperimentService.assignVariant() — F47 floorMod 버그 수정")
class ExperimentVariantAssignmentTest {
    private val experimentRepository = mockk<ExperimentRepository>()
    private val impressionRepository = mockk<ExperimentImpressionRepository>()
    private val skillInfoPort = mockk<LabSkillInfoPort>()
    private val purchaseInfoPort = mockk<LabPurchaseInfoPort>()
    private lateinit var service: ExperimentService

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
    }

    private fun runningExperiment(trafficPercentageA: Int = 50): Experiment {
        val variantA =
            ExperimentVariant(
                id = VariantId.generate(),
                skillId = skillAId,
                variantLabel = "A",
                trafficPercentage = trafficPercentageA,
            )
        val variantB =
            ExperimentVariant(
                id = VariantId.generate(),
                skillId = skillBId,
                variantLabel = "B",
                trafficPercentage =
                    100 - trafficPercentageA,
            )
        return Experiment(
            id = ExperimentId.generate(),
            creatorId = UUID.randomUUID(),
            name = "배정 테스트",
            description = null,
            status = ExperimentStatus.RUNNING,
            variants = listOf(variantA, variantB),
            startedAt = Instant.now(),
        )
    }

    @Nested
    @DisplayName("bucket 범위 보장 — [0, 99]")
    inner class BucketRange {
        @Test
        fun `should_returnBucketInRange_when_hashCodeIsIntMinValue`() {
            // Int.MIN_VALUE.mod(100) = 0 (음수 없음)
            val result = Int.MIN_VALUE.mod(100)
            assertTrue(result in 0..99, "Int.MIN_VALUE.mod(100) = $result, [0,99] 범위를 벗어남")
        }

        @Test
        fun `should_returnBucketInRange_when_hashCodeIsNegative`() {
            // 여러 음수 해시 케이스
            val negatives = listOf(-1, -50, -99, -100, -101, Int.MIN_VALUE, Int.MIN_VALUE + 1)
            negatives.forEach { hash ->
                val bucket = hash.mod(100)
                assertTrue(bucket in 0..99, "hash=$hash → bucket=$bucket, [0,99] 범위를 벗어남")
            }
        }

        @Test
        fun `should_notProduceNegativeBucket_when_using_mod`() {
            // abs 방식 버그 재현: abs(Int.MIN_VALUE) == Int.MIN_VALUE (음수)
            val buggyResult = Math.abs(Int.MIN_VALUE) % 100
            assertTrue(buggyResult < 0, "abs 버그: abs(Int.MIN_VALUE) % 100 = $buggyResult (음수여야 함)")

            // mod 방식은 항상 0 이상
            val fixedResult = Int.MIN_VALUE.mod(100)
            assertTrue(fixedResult >= 0, "mod 수정: Int.MIN_VALUE.mod(100) = $fixedResult (0 이상이어야 함)")
        }
    }

    @Nested
    @DisplayName("배정 비율 검증 — 50:50 ±2%")
    inner class AssignmentRatio {
        @Test
        fun `should_assignVariantsWithin2PercentTolerance_when_trafficIs50_50`() {
            val experiment = runningExperiment(trafficPercentageA = 50)
            every { experimentRepository.findById(experiment.id) } returns experiment
            // 모든 사용자에게 첫 배정 (impressionRepository.findVariantIdByExperimentAndUser → null)
            every { impressionRepository.findVariantIdByExperimentAndUser(any(), any()) } returns null
            every { impressionRepository.save(any(), any(), any()) } returns Unit

            val totalTrials = 10_000
            var countA = 0

            repeat(totalTrials) {
                val userId = UUID.randomUUID()
                val result = service.assignVariant(experiment.id.value, userId)
                if (result.variantLabel == "A") countA++
            }

            val ratioA = countA.toDouble() / totalTrials
            // 50:50 기대, ±2% 허용 → [0.48, 0.52]
            assertTrue(ratioA in 0.48..0.52) {
                "A 배정 비율 ${"%.4f".format(ratioA)} 이 [0.48, 0.52] 범위를 벗어남 (countA=$countA / $totalTrials)"
            }
        }
    }
}
