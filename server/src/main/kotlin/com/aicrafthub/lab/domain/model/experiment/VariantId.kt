package com.aicrafthub.lab.domain.model.experiment

import java.util.UUID

/** ExperimentVariant 식별자 (public_id UUID 기반, API 외부 노출용) */
@JvmInline
value class VariantId(
    val value: UUID,
) {
    companion object {
        fun generate(): VariantId = VariantId(UUID.randomUUID())

        fun from(value: String): VariantId = VariantId(UUID.fromString(value))
    }

    override fun toString(): String = value.toString()
}
