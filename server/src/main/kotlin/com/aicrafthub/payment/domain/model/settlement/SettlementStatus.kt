package com.aicrafthub.payment.domain.model.settlement

/**
 * 정산 처리 상태.
 */
enum class SettlementStatus {
    /** 정산 대기 중 */
    PENDING,

    /** 정산 처리 중 */
    PROCESSING,

    /** 정산 완료 */
    COMPLETED,

    /** 정산 실패 */
    FAILED,
}
