package com.aicrafthub.payment.domain.model.shared

import java.util.UUID

/**
 * 결제 트랜잭션 식별자. UUID 기반.
 * purchase, settlement sub-concept에서 공유되므로 shared에 위치한다.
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
