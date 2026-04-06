package com.aicrafthub.notification.application.port.outbound

import java.math.BigDecimal

/**
 * 이메일 발송 포트.
 */
interface EmailSenderPort {
    fun sendVerificationEmail(
        to: String,
        nickname: String,
        verificationLink: String,
    )

    fun sendPurchaseConfirmation(
        to: String,
        nickname: String,
        skillTitle: String,
        amount: BigDecimal,
    )

    fun sendReviewNotification(
        to: String,
        nickname: String,
        skillTitle: String,
        reviewerName: String,
        rating: Int,
    )

    fun sendSettlementNotification(
        to: String,
        nickname: String,
        amount: BigDecimal,
    )
}
