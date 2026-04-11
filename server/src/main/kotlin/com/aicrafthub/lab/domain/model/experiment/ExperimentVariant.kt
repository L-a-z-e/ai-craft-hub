package com.aicrafthub.lab.domain.model.experiment

import java.util.UUID

/** A/B 테스트 변형 (value object) */
data class ExperimentVariant(
    val id: VariantId,
    val skillId: UUID,
    val variantLabel: String,
    val trafficPercentage: Int = 50,
)
