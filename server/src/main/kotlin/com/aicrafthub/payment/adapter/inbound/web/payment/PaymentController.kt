package com.aicrafthub.payment.adapter.inbound.web.payment

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.common.adapter.inbound.web.dto.PageResponse
import com.aicrafthub.payment.adapter.inbound.web.payment.dto.AccessCheckResponse
import com.aicrafthub.payment.adapter.inbound.web.payment.dto.ConfirmPaymentRequest
import com.aicrafthub.payment.adapter.inbound.web.payment.dto.CreatePaymentRequest
import com.aicrafthub.payment.adapter.inbound.web.payment.dto.PurchaseResponse
import com.aicrafthub.payment.adapter.inbound.web.payment.dto.RefundRequest
import com.aicrafthub.payment.adapter.inbound.web.payment.dto.TransactionResponse
import com.aicrafthub.payment.application.dto.shared.ConfirmPaymentCommand
import com.aicrafthub.payment.application.dto.shared.CreatePaymentCommand
import com.aicrafthub.payment.application.dto.shared.RefundCommand
import com.aicrafthub.payment.application.port.inbound.payment.ConfirmPaymentUseCase
import com.aicrafthub.payment.application.port.inbound.payment.CreatePaymentUseCase
import com.aicrafthub.payment.application.port.inbound.purchase.GetPurchasesUseCase
import com.aicrafthub.payment.application.port.inbound.payment.RefundUseCase
import com.aicrafthub.payment.application.port.outbound.SkillInfoPort
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse

/**
 * 주문(결제) 생성, 확인, 환불, 구매 내역 조회 API.
 */
@Tag(name = "Orders", description = "주문 관리 API")
@RestController
@RequestMapping("/api/v1/orders")
class PaymentController(
    private val createPaymentUseCase: CreatePaymentUseCase,
    private val confirmPaymentUseCase: ConfirmPaymentUseCase,
    private val refundUseCase: RefundUseCase,
    private val getPurchasesUseCase: GetPurchasesUseCase,
    private val skillInfoPort: SkillInfoPort,
) {
    @Operation(summary = "결제 생성", description = "PENDING 상태의 결제 트랜잭션을 생성한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "201", description = "결제 생성 성공")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createPayment(
        @AuthenticationPrincipal userId: UUID,
        @Valid @RequestBody request: CreatePaymentRequest,
    ): ApiResponse<TransactionResponse> {
        val skillAuthorId =
            skillInfoPort.getSkillAuthorId(request.skillId)
                ?: throw IllegalArgumentException("존재하지 않는 스킬입니다: ${request.skillId}")
        val result =
            createPaymentUseCase.create(
                command =
                    CreatePaymentCommand(
                        skillId = request.skillId,
                        amount = request.amount,
                        skillAuthorId = skillAuthorId,
                    ),
                buyerId = userId,
            )
        return ApiResponse.success(TransactionResponse.from(result))
    }

    @Operation(summary = "결제 확인", description = "PG사 결제 승인을 처리한다. 트랜잭션 확정, 구매/정산 기록을 생성한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "200", description = "결제 확인 성공")
    @PostMapping("/confirm")
    fun confirmPayment(
        @AuthenticationPrincipal userId: UUID,
        @Valid @RequestBody request: ConfirmPaymentRequest,
    ): ApiResponse<TransactionResponse> {
        val result =
            confirmPaymentUseCase.confirm(
                command =
                    ConfirmPaymentCommand(
                        orderId = request.orderId,
                        paymentKey = request.paymentKey,
                        amount = request.amount,
                    ),
                buyerId = userId,
            )
        return ApiResponse.success(TransactionResponse.from(result))
    }

    @Operation(summary = "환불", description = "결제를 환불한다. PG사에 취소 요청 후 트랜잭션을 환불 상태로 변경한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "200", description = "환불 성공")
    @PostMapping("/refund")
    fun refund(
        @AuthenticationPrincipal userId: UUID,
        @Valid @RequestBody request: RefundRequest,
    ): ApiResponse<TransactionResponse> {
        val result =
            refundUseCase.refund(
                command =
                    RefundCommand(
                        orderId = request.orderId,
                        reason = request.reason,
                    ),
                buyerId = userId,
            )
        return ApiResponse.success(TransactionResponse.from(result))
    }

    @Operation(summary = "내 구매 내역 조회", description = "인증된 사용자의 구매 내역을 페이지 단위로 조회한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/purchases")
    fun getPurchases(
        @AuthenticationPrincipal userId: UUID,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
    ): ApiResponse<PageResponse<PurchaseResponse>> {
        val result = getPurchasesUseCase.getByBuyerId(userId, page, size)
        return ApiResponse.success(
            PageResponse(
                items = result.items.map { PurchaseResponse.from(it) },
                page = page,
                size = size,
                totalElements = result.totalElements,
                totalPages = result.totalPages,
            ),
        )
    }

    @Operation(summary = "접근 권한 확인", description = "구매자가 해당 스킬에 접근 권한이 있는지 확인한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "200", description = "확인 성공")
    @GetMapping("/purchases/{skillId}/access")
    fun checkAccess(
        @AuthenticationPrincipal userId: UUID,
        @PathVariable skillId: UUID,
    ): ApiResponse<AccessCheckResponse> {
        val hasAccess = getPurchasesUseCase.hasAccess(userId, skillId)
        return ApiResponse.success(AccessCheckResponse(hasAccess = hasAccess))
    }
}
