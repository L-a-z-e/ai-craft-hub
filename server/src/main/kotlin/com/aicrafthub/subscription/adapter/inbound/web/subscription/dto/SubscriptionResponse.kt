package com.aicrafthub.subscription.adapter.inbound.web.subscription.dto

import com.aicrafthub.subscription.application.dto.shared.SubscriptionResult
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionPaymentLog
import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "구독 정보")
data class SubscriptionResponse(
    @Schema(description = "구독 ID")
    val id: String,
    @Schema(description = "사용자 ID")
    val userId: String,
    @Schema(description = "구독 상태", example = "ACTIVE")
    val status: String,
    @Schema(description = "구독 플랜 유형", example = "PRO")
    val planType: String,
    @Schema(description = "현재 기간 시작")
    val currentPeriodStart: String,
    @Schema(description = "현재 기간 종료")
    val currentPeriodEnd: String,
    @Schema(description = "취소일시")
    val cancelledAt: String?,
    @Schema(description = "생성일시")
    val createdAt: String,
) {
    companion object {
        fun from(result: SubscriptionResult): SubscriptionResponse =
            SubscriptionResponse(
                id = result.id.toString(),
                userId = result.userId.toString(),
                status = result.status.name,
                planType = result.planType,
                currentPeriodStart = result.currentPeriodStart.toString(),
                currentPeriodEnd = result.currentPeriodEnd.toString(),
                cancelledAt = result.cancelledAt?.toString(),
                createdAt = result.createdAt.toString(),
            )
    }
}

@Schema(description = "구독 결제 로그")
data class SubscriptionPaymentLogResponse(
    @Schema(description = "로그 ID")
    val id: String,
    @Schema(description = "PG 주문 ID")
    val pgOrderId: String,
    @Schema(description = "결제 금액")
    val amount: Long,
    @Schema(description = "결제 상태", example = "SUCCESS")
    val status: String,
    @Schema(description = "결제 키")
    val paymentKey: String?,
    @Schema(description = "실패 사유")
    val failureReason: String?,
    @Schema(description = "생성일시")
    val createdAt: String,
) {
    companion object {
        fun from(log: SubscriptionPaymentLog): SubscriptionPaymentLogResponse =
            SubscriptionPaymentLogResponse(
                id = log.id.toString(),
                pgOrderId = log.pgOrderId,
                amount = log.amount.toLong(),
                status = log.status.name,
                paymentKey = log.paymentKey,
                failureReason = log.failureReason,
                createdAt = log.createdAt.toString(),
            )
    }
}
