package com.aicrafthub.lab.application.port.outbound.experiment

import java.time.Instant
import java.util.UUID

/** Experiment Impression 저장소 Output Port */
interface ExperimentImpressionRepository {
    fun save(
        experimentId: UUID,
        variantId: UUID,
        userId: UUID,
    )

    fun findVariantIdByExperimentAndUser(
        experimentId: UUID,
        userId: UUID,
    ): UUID?

    fun countByVariantId(variantId: UUID): Long

    fun countByVariantIdInPeriod(
        variantId: UUID,
        startAt: Instant,
        endAt: Instant,
    ): Long
}
