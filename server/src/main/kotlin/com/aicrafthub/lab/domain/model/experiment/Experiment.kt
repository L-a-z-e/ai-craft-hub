package com.aicrafthub.lab.domain.model.experiment

import com.aicrafthub.common.domain.model.BaseEntity
import java.time.Instant
import java.util.UUID

/** A/B 테스트 실험. 2개 스킬 변형의 성과를 비교한다. */
class Experiment(
    id: ExperimentId,
    val internalId: Long = 0L,
    val creatorId: UUID,
    val name: String,
    val description: String?,
    val status: ExperimentStatus = ExperimentStatus.DRAFT,
    val variants: List<ExperimentVariant> = emptyList(),
    val winnerVariantId: VariantId? = null,
    val resultSummary: String? = null,
    val startedAt: Instant? = null,
    val endedAt: Instant? = null,
    createdAt: Instant = Instant.now(),
    updatedAt: Instant = Instant.now(),
) : BaseEntity<ExperimentId>(id, createdAt, updatedAt) {
    fun start(): Experiment =
        Experiment(
            id = id,
            internalId = internalId,
            creatorId = creatorId,
            name = name,
            description = description,
            status = ExperimentStatus.RUNNING,
            variants = variants,
            winnerVariantId = null,
            resultSummary = null,
            startedAt = Instant.now(),
            endedAt = null,
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )

    fun complete(
        winnerId: VariantId,
        resultSummary: String? = null,
    ): Experiment =
        Experiment(
            id = id,
            internalId = internalId,
            creatorId = creatorId,
            name = name,
            description = description,
            status = ExperimentStatus.COMPLETED,
            variants = variants,
            winnerVariantId = winnerId,
            resultSummary = resultSummary,
            startedAt = startedAt,
            endedAt = Instant.now(),
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )

    fun cancel(): Experiment =
        Experiment(
            id = id,
            internalId = internalId,
            creatorId = creatorId,
            name = name,
            description = description,
            status = ExperimentStatus.CANCELLED,
            variants = variants,
            winnerVariantId = null,
            resultSummary = resultSummary,
            startedAt = startedAt,
            endedAt = Instant.now(),
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )

    companion object {
        fun create(
            creatorId: UUID,
            name: String,
            description: String?,
            variants: List<ExperimentVariant>,
        ): Experiment =
            Experiment(
                id = ExperimentId.generate(),
                creatorId = creatorId,
                name = name,
                description = description,
                variants = variants,
            )
    }
}
