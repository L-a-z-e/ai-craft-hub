package com.aicrafthub.payment.domain.model.payment

/**
 * 결제 트랜잭션 상태.
 */
enum class PaymentStatus {
    /** 결제 대기 중 */
    PENDING,

    /** 결제 승인 완료 */
    CONFIRMED,

    /** 결제 실패 */
    FAILED,

    /** 결제 취소 */
    CANCELLED,

    /** 환불 완료 */
    REFUNDED,
}
