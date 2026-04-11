package com.aicrafthub.payment.adapter.inbound.web.payment.dto

import com.aicrafthub.payment.application.dto.shared.PurchaseResult
import com.aicrafthub.payment.application.dto.shared.SettlementResult
import com.aicrafthub.payment.application.dto.shared.TransactionResult
import io.swagger.v3.oas.annotations.media.Schema
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/**
 * 트랜잭션 응답.
 */
@Schema(description = "트랜잭션 응답")
data class TransactionResponse(
    @field:Schema(description = "트랜잭션 ID")
    val id: UUID,
    @field:Schema(description = "구매자 ID")
    val buyerId: UUID,
    @field:Schema(description = "스킬 ID")
    val skillId: UUID,
    @field:Schema(description = "주문 ID")
    val orderId: String,
    @field:Schema(description = "결제 금액")
    val amount: BigDecimal,
    @field:Schema(description = "트랜잭션 상태 (PENDING, CONFIRMED, REFUNDED, FAILED)")
    val status: String,
    @field:Schema(description = "생성일시")
    val createdAt: Instant,
) {
    companion object {
        /**
         * Application 결과 DTO에서 응답 DTO를 생성한다.
         */
        fun from(result: TransactionResult): TransactionResponse =
            TransactionResponse(
                id = result.id,
                buyerId = result.buyerId,
                skillId = result.skillId,
                orderId = result.orderId,
                amount = result.amount,
                status = result.status,
                createdAt = result.createdAt,
            )
    }
}

/**
 * 구매 기록 응답.
 */
@Schema(description = "구매 기록 응답")
data class PurchaseResponse(
    @field:Schema(description = "구매 ID")
    val id: UUID,
    @field:Schema(description = "구매자 ID")
    val buyerId: UUID,
    @field:Schema(description = "스킬 ID")
    val skillId: UUID,
    @field:Schema(description = "스킬 제목")
    val skillTitle: String?,
    @field:Schema(description = "구매일시")
    val purchasedAt: Instant,
) {
    companion object {
        /**
         * Application 결과 DTO에서 응답 DTO를 생성한다.
         */
        fun from(result: PurchaseResult): PurchaseResponse =
            PurchaseResponse(
                id = result.id,
                buyerId = result.buyerId,
                skillId = result.skillId,
                skillTitle = result.skillTitle,
                purchasedAt = result.purchasedAt,
            )
    }
}

/**
 * 정산 기록 응답.
 */
@Schema(description = "정산 기록 응답")
data class SettlementResponse(
    @field:Schema(description = "정산 ID")
    val id: Long,
    @field:Schema(description = "판매자 ID")
    val sellerId: UUID,
    @field:Schema(description = "판매 금액")
    val sellAmount: BigDecimal,
    @field:Schema(description = "수수료")
    val feeAmount: BigDecimal,
    @field:Schema(description = "정산 금액 (판매액 - 수수료)")
    val netAmount: BigDecimal,
    @field:Schema(description = "통화 코드", example = "KRW")
    val currency: String,
    @field:Schema(description = "정산 상태 (PENDING, COMPLETED)")
    val status: String,
    @field:Schema(description = "정산 완료일시")
    val settledAt: Instant?,
    @field:Schema(description = "생성일시")
    val createdAt: Instant,
) {
    companion object {
        /**
         * Application 결과 DTO에서 응답 DTO를 생성한다.
         */
        fun from(result: SettlementResult): SettlementResponse =
            SettlementResponse(
                id = result.id,
                sellerId = result.sellerId,
                sellAmount = result.sellAmount,
                feeAmount = result.feeAmount,
                netAmount = result.netAmount,
                currency = result.currency,
                status = result.status,
                settledAt = result.settledAt,
                createdAt = result.createdAt,
            )
    }
}

/**
 * 접근 권한 확인 응답.
 */
@Schema(description = "접근 권한 확인 응답")
data class AccessCheckResponse(
    @field:Schema(description = "접근 권한 보유 여부")
    val hasAccess: Boolean,
)
