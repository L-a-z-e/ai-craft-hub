package com.aicrafthub.notification.domain.model.notification

/**
 * 알림 유형.
 */
enum class NotificationType {
    /** 구매 완료 */
    PURCHASE_COMPLETE,

    /** 리뷰 수신 */
    REVIEW_RECEIVED,

    /** 정산 완료 */
    SETTLEMENT_COMPLETE,

    /** 이메일 인증 */
    EMAIL_VERIFICATION,

    /** 구독 활성화 */
    SUBSCRIPTION_ACTIVATED,

    /** 시스템 알림 */
    SYSTEM,
}
