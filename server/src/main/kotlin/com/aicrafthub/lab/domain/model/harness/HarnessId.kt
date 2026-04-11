package com.aicrafthub.lab.domain.model.harness

import java.util.UUID

/** Harness 식별자 */
@JvmInline
value class HarnessId(
    val value: UUID,
) {
    companion object {
        fun generate(): HarnessId = HarnessId(UUID.randomUUID())

        fun from(value: String): HarnessId = HarnessId(UUID.fromString(value))
    }

    override fun toString(): String = value.toString()
}
