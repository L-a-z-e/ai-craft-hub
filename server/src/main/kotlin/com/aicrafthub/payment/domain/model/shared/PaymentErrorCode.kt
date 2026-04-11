package com.aicrafthub.payment.domain.model.shared

import com.aicrafthub.common.domain.model.ErrorCode

enum class PaymentErrorCode(
    override val code: String,
    override val httpStatus: Int,
    override val message: String,
) : ErrorCode {
    TRANSACTION_NOT_FOUND("PM-0001", 404, "Transaction not found"),
    PAYMENT_ALREADY_CONFIRMED("PM-0002", 409, "Payment already confirmed"),
    PAYMENT_CONFIRMATION_FAILED("PM-0003", 502, "Payment confirmation failed"),
    REFUND_NOT_ALLOWED("PM-0004", 422, "Refund not allowed"),
    ALREADY_PURCHASED("PM-0005", 409, "Already purchased this skill"),
    SELF_PURCHASE_NOT_ALLOWED("PM-0006", 403, "Cannot purchase your own skill"),
    SKILL_NOT_PURCHASABLE("PM-0007", 422, "Skill is not purchasable"),
    PRICE_MISMATCH("PM-0008", 400, "Price mismatch"),
}
