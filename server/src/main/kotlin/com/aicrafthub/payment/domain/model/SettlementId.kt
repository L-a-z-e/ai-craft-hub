package com.aicrafthub.payment.domain.model

import java.util.UUID

/**
 * 정산 기록 식별자. UUID 기반.
 */
@JvmInline
value class SettlementId(
    val value: UUID,
) {
    companion object {
        fun generate(): SettlementId = SettlementId(UUID.randomUUID())

        fun from(value: String): SettlementId = SettlementId(UUID.fromString(value))
    }

    override fun toString(): String = value.toString()
}
