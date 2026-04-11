package com.aicrafthub.lab.application.dto.experiment

import com.aicrafthub.lab.domain.model.experiment.Experiment
import com.aicrafthub.lab.domain.model.experiment.ExperimentVariant
import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant
import java.util.UUID

@Schema(description = "Experiment 결과")
data class ExperimentResult(
    val id: UUID,
    val creatorId: UUID,
    val name: String,
    val description: String?,
    val status: String,
    val variants: List<VariantResult>,
    val winnerVariantId: UUID?,
    val resultSummary: String?,
    val startedAt: Instant?,
    val endedAt: Instant?,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        fun from(
            experiment: Experiment,
            skillTitles: Map<UUID, String?> = emptyMap(),
        ): ExperimentResult =
            ExperimentResult(
                id = experiment.id.value,
                creatorId = experiment.creatorId,
                name = experiment.name,
                description = experiment.description,
                status = experiment.status.name,
                variants = experiment.variants.map { VariantResult.from(it, skillTitles[it.skillId]) },
                winnerVariantId = experiment.winnerVariantId?.value,
                resultSummary = experiment.resultSummary,
                startedAt = experiment.startedAt,
                endedAt = experiment.endedAt,
                createdAt = experiment.createdAt,
                updatedAt = experiment.updatedAt,
            )
    }
}

@Schema(description = "실험 변형")
data class VariantResult(
    val id: UUID,
    val skillId: UUID,
    val skillTitle: String?,
    val variantLabel: String,
    val trafficPercentage: Int,
) {
    companion object {
        fun from(
            variant: ExperimentVariant,
            skillTitle: String? = null,
        ): VariantResult =
            VariantResult(
                id = variant.id.value,
                skillId = variant.skillId,
                skillTitle = skillTitle,
                variantLabel = variant.variantLabel,
                trafficPercentage = variant.trafficPercentage,
            )
    }
}

@Schema(description = "실험 메트릭. DRAFT/CANCELLED 상태는 variantA/variantB가 null이다.")
data class ExperimentMetricsResult(
    val experimentId: UUID,
    val variantA: VariantMetrics?,
    val variantB: VariantMetrics?,
)

@Schema(description = "변형별 메트릭")
data class VariantMetrics(
    val variantId: UUID,
    val variantLabel: String,
    val impressions: Long,
    val purchases: Long,
    val conversionRate: Double,
)

@Schema(description = "변형 배정 결과")
data class VariantAssignmentResult(
    val variantId: UUID,
    val variantLabel: String,
    val skillId: UUID,
)
