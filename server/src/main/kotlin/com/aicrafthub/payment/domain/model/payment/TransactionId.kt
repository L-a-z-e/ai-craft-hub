package com.aicrafthub.payment.domain.model.payment

import java.util.UUID

/**
 * 결제 트랜잭션 식별자. UUID 기반.
 */
@JvmInline
value class TransactionId(
    val value: UUID,
) {
    companion object {
        fun generate(): TransactionId = TransactionId(UUID.randomUUID())

        fun from(value: String): TransactionId = TransactionId(UUID.fromString(value))
    }

    override fun toString(): String = value.toString()
}
