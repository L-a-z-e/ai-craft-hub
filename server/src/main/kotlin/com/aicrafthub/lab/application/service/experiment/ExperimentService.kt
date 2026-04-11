package com.aicrafthub.lab.application.service.experiment

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.common.domain.model.CommonErrorCode
import com.aicrafthub.lab.application.dto.experiment.ExperimentMetricsResult
import com.aicrafthub.lab.application.dto.experiment.ExperimentResult
import com.aicrafthub.lab.application.dto.experiment.VariantAssignmentResult
import com.aicrafthub.lab.application.dto.experiment.VariantMetrics
import com.aicrafthub.lab.application.port.inbound.experiment.ExperimentListResult
import com.aicrafthub.lab.application.port.inbound.experiment.ExperimentUseCase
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
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

@Service
@Transactional
class ExperimentService(
    private val experimentRepository: ExperimentRepository,
    private val impressionRepository: ExperimentImpressionRepository,
    private val skillInfoPort: LabSkillInfoPort,
    private val purchaseInfoPort: LabPurchaseInfoPort,
) : ExperimentUseCase {
    override fun create(
        name: String,
        description: String?,
        variantASkillId: UUID,
        variantBSkillId: UUID,
        trafficPercentageA: Int,
        userId: UUID,
    ): ExperimentResult {
        if (variantASkillId == variantBSkillId) {
            throw BusinessException(CommonErrorCode.INVALID_INPUT)
        }
        if (!skillInfoPort.existsPublished(variantASkillId) || !skillInfoPort.existsPublished(variantBSkillId)) {
            throw BusinessException(LabErrorCode.SKILL_NOT_FOUND)
        }

        val variants =
            listOf(
                ExperimentVariant(
                    id = VariantId.generate(),
                    skillId = variantASkillId,
                    variantLabel = "A",
                    trafficPercentage = trafficPercentageA,
                ),
                ExperimentVariant(
                    id = VariantId.generate(),
                    skillId = variantBSkillId,
                    variantLabel = "B",
                    trafficPercentage = 100 - trafficPercentageA,
                ),
            )

        val experiment =
            Experiment.create(
                creatorId = userId,
                name = name,
                description = description,
                variants = variants,
            )
        val saved = experimentRepository.save(experiment)
        return buildResult(saved)
    }

    override fun start(
        experimentId: UUID,
        userId: UUID,
    ): ExperimentResult {
        val experiment = findAndCheckOwnership(experimentId, userId)
        if (experiment.status != ExperimentStatus.DRAFT) {
            throw BusinessException(LabErrorCode.INVALID_EXPERIMENT_STATE)
        }
        if (experiment.variants.size != 2) {
            throw BusinessException(LabErrorCode.EXPERIMENT_VARIANT_LIMIT)
        }
        val started = experiment.start()
        val saved = experimentRepository.save(started)
        return buildResult(saved)
    }

    override fun complete(
        experimentId: UUID,
        winnerVariantId: UUID,
        userId: UUID,
    ): ExperimentResult {
        val experiment = findAndCheckOwnership(experimentId, userId)
        if (experiment.status != ExperimentStatus.RUNNING) {
            throw BusinessException(LabErrorCode.INVALID_EXPERIMENT_STATE)
        }
        if (experiment.variants.none { it.id.value == winnerVariantId }) {
            throw BusinessException(CommonErrorCode.INVALID_INPUT)
        }
        val completed = experiment.complete(VariantId(winnerVariantId))
        val saved = experimentRepository.save(completed)
        return buildResult(saved)
    }

    override fun cancel(
        experimentId: UUID,
        userId: UUID,
    ): ExperimentResult {
        val experiment = findAndCheckOwnership(experimentId, userId)
        if (experiment.status != ExperimentStatus.RUNNING && experiment.status != ExperimentStatus.DRAFT) {
            throw BusinessException(LabErrorCode.INVALID_EXPERIMENT_STATE)
        }
        val cancelled = experiment.cancel()
        val saved = experimentRepository.save(cancelled)
        return buildResult(saved)
    }

    @Transactional(readOnly = true)
    override fun getById(
        experimentId: UUID,
        userId: UUID,
    ): ExperimentResult {
        val experiment = findAndCheckOwnership(experimentId, userId)
        return buildResult(experiment)
    }

    @Transactional(readOnly = true)
    override fun getMyExperiments(
        userId: UUID,
        page: Int,
        size: Int,
    ): ExperimentListResult {
        val total = experimentRepository.countByCreatorId(userId)
        val totalPages = if (size > 0) ((total + size - 1) / size).toInt() else 0
        if (total == 0L) return ExperimentListResult(emptyList(), 0, 0)

        val items = experimentRepository.findByCreatorId(userId, page, size)
        return ExperimentListResult(
            items = items.map { buildResult(it) },
            totalElements = total,
            totalPages = totalPages,
        )
    }

    @Transactional(readOnly = true)
    override fun getMetrics(
        experimentId: UUID,
        userId: UUID,
    ): ExperimentMetricsResult {
        val experiment = findAndCheckOwnership(experimentId, userId)

        // DRAFT/CANCELLED 상태 실험은 메트릭을 제공하지 않는다
        if (experiment.status == ExperimentStatus.DRAFT || experiment.status == ExperimentStatus.CANCELLED) {
            return ExperimentMetricsResult(
                experimentId = experiment.id.value,
                variantA = null,
                variantB = null,
            )
        }

        val variantA = experiment.variants.first { it.variantLabel == "A" }
        val variantB = experiment.variants.first { it.variantLabel == "B" }
        // RUNNING/COMPLETED 상태에서 startedAt이 null이면 도메인 불일치 — 데이터 0 반환으로 은폐하지 않고 예외를 던진다
        val periodStart =
            experiment.startedAt
                ?: throw BusinessException(LabErrorCode.INVALID_EXPERIMENT_STATE)
        val periodEnd = experiment.endedAt ?: Instant.now()

        return ExperimentMetricsResult(
            experimentId = experiment.id.value,
            variantA = buildVariantMetrics(variantA, periodStart, periodEnd),
            variantB = buildVariantMetrics(variantB, periodStart, periodEnd),
        )
    }

    override fun assignVariant(
        experimentId: UUID,
        userId: UUID,
    ): VariantAssignmentResult {
        val experiment =
            experimentRepository.findById(ExperimentId(experimentId))
                ?: throw BusinessException(LabErrorCode.EXPERIMENT_NOT_FOUND)

        if (experiment.status != ExperimentStatus.RUNNING) {
            throw BusinessException(LabErrorCode.INVALID_EXPERIMENT_STATE)
        }

        // 이미 배정된 경우 동일 변형 반환
        val existingVariantId = impressionRepository.findVariantIdByExperimentAndUser(experiment.id.value, userId)
        if (existingVariantId != null) {
            val variant = experiment.variants.first { it.id.value == existingVariantId }
            return VariantAssignmentResult(
                variantId = variant.id.value,
                variantLabel = variant.variantLabel,
                skillId = variant.skillId,
            )
        }

        // 결정적 배정: hash(experimentId + userId) % 100
        // Math.floorMod 또는 Int.mod()를 사용해 Int.MIN_VALUE.absoluteValue 버그를 회피한다
        val hashValue = "$experimentId-$userId".hashCode().mod(100)
        val variantA = experiment.variants.first { it.variantLabel == "A" }
        val assigned =
            if (hashValue <
                variantA.trafficPercentage
            ) {
                variantA
            } else {
                experiment.variants.first { it.variantLabel == "B" }
            }

        impressionRepository.save(experiment.id.value, assigned.id.value, userId)

        return VariantAssignmentResult(
            variantId = assigned.id.value,
            variantLabel = assigned.variantLabel,
            skillId = assigned.skillId,
        )
    }

    private fun findAndCheckOwnership(
        experimentId: UUID,
        userId: UUID,
    ): Experiment {
        val experiment =
            experimentRepository.findById(ExperimentId(experimentId))
                ?: throw BusinessException(LabErrorCode.EXPERIMENT_NOT_FOUND)
        if (experiment.creatorId != userId) {
            throw BusinessException(LabErrorCode.EXPERIMENT_PERMISSION_DENIED)
        }
        return experiment
    }

    private fun buildResult(experiment: Experiment): ExperimentResult {
        val skillIds = experiment.variants.map { it.skillId }
        val skillTitles = skillInfoPort.getSkillSummaries(skillIds).associate { it.id to it.title }
        return ExperimentResult.from(experiment, skillTitles)
    }

    private fun buildVariantMetrics(
        variant: ExperimentVariant,
        periodStart: Instant,
        periodEnd: Instant,
    ): VariantMetrics {
        val impressions = impressionRepository.countByVariantIdInPeriod(variant.id.value, periodStart, periodEnd)
        val purchases = purchaseInfoPort.countBySkillIdInPeriod(variant.skillId, periodStart, periodEnd)
        val conversionRate = if (impressions > 0) purchases.toDouble() / impressions else 0.0
        return VariantMetrics(
            variantId = variant.id.value,
            variantLabel = variant.variantLabel,
            impressions = impressions,
            purchases = purchases,
            conversionRate = conversionRate,
        )
    }
}
