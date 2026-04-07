package com.aicrafthub.subscription.adapter.inbound.web

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.subscription.adapter.inbound.web.dto.SubscribeRequest
import com.aicrafthub.subscription.adapter.inbound.web.dto.SubscriptionPaymentLogResponse
import com.aicrafthub.subscription.adapter.inbound.web.dto.SubscriptionResponse
import com.aicrafthub.subscription.application.dto.SubscribeCommand
import com.aicrafthub.subscription.application.port.inbound.CancelSubscriptionUseCase
import com.aicrafthub.subscription.application.port.inbound.GetSubscriptionUseCase
import com.aicrafthub.subscription.application.port.inbound.SubscribeUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID

@Tag(name = "Subscription", description = "구독 관리 API")
@RestController
@RequestMapping("/api/v1/subscriptions")
@SecurityRequirement(name = "bearerAuth")
class SubscriptionController(
    private val subscribeUseCase: SubscribeUseCase,
    private val cancelSubscriptionUseCase: CancelSubscriptionUseCase,
    private val getSubscriptionUseCase: GetSubscriptionUseCase,
) {
    @Operation(summary = "Pro 구독 신청", description = "빌링키를 발급받고 첫 결제를 진행한다")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun subscribe(
        @AuthenticationPrincipal userId: String,
        @Valid @RequestBody request: SubscribeRequest,
    ): ApiResponse<SubscriptionResponse> {
        val result =
            subscribeUseCase.subscribe(
                command = SubscribeCommand(authKey = request.authKey, customerKey = request.customerKey),
                userId = UUID.fromString(userId),
            )
        return ApiResponse.success(SubscriptionResponse.from(result))
    }

    @Operation(summary = "내 구독 조회", description = "현재 사용자의 구독 상태를 조회한다")
    @GetMapping("/me")
    fun getMySubscription(
        @AuthenticationPrincipal userId: String,
    ): ApiResponse<SubscriptionResponse?> {
        val result = getSubscriptionUseCase.getByUserId(UUID.fromString(userId))
        return ApiResponse.success(result?.let { SubscriptionResponse.from(it) })
    }

    @Operation(summary = "구독 취소", description = "현재 기간 끝까지 접근은 유지된다")
    @DeleteMapping("/me")
    fun cancelSubscription(
        @AuthenticationPrincipal userId: String,
    ): ApiResponse<SubscriptionResponse> {
        val result = cancelSubscriptionUseCase.cancel(UUID.fromString(userId))
        return ApiResponse.success(SubscriptionResponse.from(result))
    }

    @Operation(summary = "구독 결제 이력 조회", description = "구독 관련 결제 이력을 조회한다")
    @GetMapping("/me/payment-logs")
    fun getPaymentLogs(
        @AuthenticationPrincipal userId: String,
    ): ApiResponse<List<SubscriptionPaymentLogResponse>> {
        val logs = getSubscriptionUseCase.getPaymentLogs(UUID.fromString(userId))
        return ApiResponse.success(logs.map { SubscriptionPaymentLogResponse.from(it) })
    }
}
