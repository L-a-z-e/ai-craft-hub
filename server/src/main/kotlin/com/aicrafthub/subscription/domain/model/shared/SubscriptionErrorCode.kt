package com.aicrafthub.subscription.domain.model.shared

import com.aicrafthub.common.domain.model.ErrorCode

enum class SubscriptionErrorCode(
    override val code: String,
    override val httpStatus: Int,
    override val message: String,
) : ErrorCode {
    SUBSCRIPTION_NOT_FOUND("SB-0001", 404, "Subscription not found"),
    SUBSCRIPTION_ALREADY_ACTIVE("SB-0002", 409, "Active subscription already exists"),
    BILLING_KEY_ISSUANCE_FAILED("SB-0003", 502, "Billing key issuance failed"),
    BILLING_CHARGE_FAILED("SB-0004", 502, "Billing charge failed"),
    SUBSCRIPTION_ALREADY_CANCELLED("SB-0005", 409, "Subscription already cancelled"),
    PRO_SUBSCRIPTION_REQUIRED("SB-0006", 403, "Pro subscription required"),
}
