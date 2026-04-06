package com.aicrafthub.payment.domain.model

import java.util.UUID

/**
 * PG사 결제 기록 식별자. UUID 기반.
 */
@JvmInline
value class PaymentRecordId(
    val value: UUID,
) {
    companion object {
        fun generate(): PaymentRecordId = PaymentRecordId(UUID.randomUUID())

        fun from(value: String): PaymentRecordId = PaymentRecordId(UUID.fromString(value))
    }

    override fun toString(): String = value.toString()
}
