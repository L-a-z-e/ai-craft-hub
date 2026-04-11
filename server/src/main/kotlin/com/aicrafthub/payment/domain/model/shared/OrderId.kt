package com.aicrafthub.payment.domain.model.shared

import java.util.UUID

/**
 * 주문 식별자. "ORDER-{UUID}" 형식의 문자열 기반.
 */
@JvmInline
value class OrderId(
    val value: String,
) {
    companion object {
        fun generate(): OrderId = OrderId("ORDER-${UUID.randomUUID()}")
    }

    override fun toString(): String = value
}
