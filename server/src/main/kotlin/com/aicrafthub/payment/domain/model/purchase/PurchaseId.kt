package com.aicrafthub.payment.domain.model.purchase

import java.util.UUID

/**
 * 구매 내역 식별자. UUID 기반.
 */
@JvmInline
value class PurchaseId(
    val value: UUID,
) {
    companion object {
        fun generate(): PurchaseId = PurchaseId(UUID.randomUUID())

        fun from(value: String): PurchaseId = PurchaseId(UUID.fromString(value))
    }

    override fun toString(): String = value.toString()
}
