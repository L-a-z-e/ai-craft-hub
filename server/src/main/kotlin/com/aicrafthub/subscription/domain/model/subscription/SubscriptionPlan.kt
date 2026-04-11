package com.aicrafthub.subscription.domain.model.subscription

import java.math.BigDecimal

/**
 * Pro 구독 플랜 상수. 추후 다중 플랜 시 enum/entity로 확장.
 */
object SubscriptionPlan {
    const val PLAN_NAME: String = "PRO"
    val MONTHLY_PRICE: BigDecimal = BigDecimal("9900")
    const val PERIOD_DAYS: Long = 30
    const val ORDER_NAME: String = "AI Craft Hub Pro 월간 구독"
}
