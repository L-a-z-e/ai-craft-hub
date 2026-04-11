package com.aicrafthub.payment.domain.model.settlement

/**
 * 정산 기록 식별자. DB 내부 BIGSERIAL PK 기반.
 * 외부에 노출되지 않으므로 Long으로 관리한다.
 */
@JvmInline
value class SettlementId(
    val value: Long,
) {
    companion object {
        fun generate(): SettlementId = SettlementId(0L)
    }

    override fun toString(): String = value.toString()
}
