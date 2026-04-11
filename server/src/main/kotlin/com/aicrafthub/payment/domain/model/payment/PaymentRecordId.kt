package com.aicrafthub.payment.domain.model.payment

/**
 * PG사 결제 기록 식별자. DB 내부 BIGSERIAL PK 기반.
 * 외부에 노출되지 않으므로 Long으로 관리한다.
 */
@JvmInline
value class PaymentRecordId(
    val value: Long,
) {
    companion object {
        fun generate(): PaymentRecordId = PaymentRecordId(0L)
    }

    override fun toString(): String = value.toString()
}
