package com.aicrafthub.lab.application.port.inbound.experiment

import com.aicrafthub.lab.application.dto.experiment.ExperimentMetricsResult
import com.aicrafthub.lab.application.dto.experiment.ExperimentResult
import com.aicrafthub.lab.application.dto.experiment.VariantAssignmentResult
import java.util.UUID

/** Experiment Input Port */
interface ExperimentUseCase {
    fun create(
        name: String,
        description: String?,
        variantASkillId: UUID,
        variantBSkillId: UUID,
        trafficPercentageA: Int,
        userId: UUID,
    ): ExperimentResult

    fun start(
        experimentId: UUID,
        userId: UUID,
    ): ExperimentResult

    fun complete(
        experimentId: UUID,
        winnerVariantId: UUID,
        userId: UUID,
    ): ExperimentResult

    fun cancel(
        experimentId: UUID,
        userId: UUID,
    ): ExperimentResult

    fun getById(
        experimentId: UUID,
        userId: UUID,
    ): ExperimentResult

    fun getMyExperiments(
        userId: UUID,
        page: Int,
        size: Int,
    ): ExperimentListResult

    fun getMetrics(
        experimentId: UUID,
        userId: UUID,
    ): ExperimentMetricsResult

    fun assignVariant(
        experimentId: UUID,
        userId: UUID,
    ): VariantAssignmentResult
}

data class ExperimentListResult(
    val items: List<ExperimentResult>,
    val totalElements: Long,
    val totalPages: Int,
)
