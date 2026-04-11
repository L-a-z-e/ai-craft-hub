package com.aicrafthub.payment.adapter.inbound.web.settlement

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.common.adapter.inbound.web.dto.PageResponse
import com.aicrafthub.payment.adapter.inbound.web.payment.dto.SettlementResponse
import com.aicrafthub.payment.application.port.inbound.settlement.GetSettlementsUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.RestController
import java.util.UUID
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse

/**
 * 정산 내역 조회 API.
 */
@Tag(name = "Settlements", description = "정산 관리 API")
@RestController
@RequestMapping("/api/v1/settlements")
class SettlementController(
    private val getSettlementsUseCase: GetSettlementsUseCase,
) {
    @Operation(summary = "내 정산 내역 조회", description = "판매자의 정산 내역을 페이지 단위로 조회한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping
    fun getSettlements(
        @AuthenticationPrincipal userId: UUID,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
    ): ApiResponse<PageResponse<SettlementResponse>> {
        val result = getSettlementsUseCase.getBySellerId(userId, page, size)
        return ApiResponse.success(
            PageResponse(
                items = result.items.map { SettlementResponse.from(it) },
                page = page,
                size = size,
                totalElements = result.totalElements,
                totalPages = result.totalPages,
            ),
        )
    }
}
