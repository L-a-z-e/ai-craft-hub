package com.aicrafthub.lab.domain.model.experiment

import java.util.UUID

/** Experiment 식별자 */
@JvmInline
value class ExperimentId(
    val value: UUID,
) {
    companion object {
        fun generate(): ExperimentId = ExperimentId(UUID.randomUUID())

        fun from(value: String): ExperimentId = ExperimentId(UUID.fromString(value))
    }

    override fun toString(): String = value.toString()
}
