package com.aicrafthub.subscription.domain.model.subscription

enum class SubscriptionStatus {
    /** 활성 구독 */
    ACTIVE,

    /** 사용자 취소 — 현재 기간 끝까지 접근 유지 */
    CANCELLED,

    /** 기간 만료 */
    EXPIRED,

    /** 결제 실패로 유예 상태 */
    PAST_DUE,
}
