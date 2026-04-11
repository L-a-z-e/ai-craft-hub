package com.aicrafthub.lab.adapter.inbound.web.watermark

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.lab.adapter.inbound.web.shared.dto.ApplyWatermarkRequest
import com.aicrafthub.lab.adapter.inbound.web.shared.dto.VerifyWatermarkRequest
import com.aicrafthub.lab.application.dto.watermark.WatermarkVerifyResult
import com.aicrafthub.lab.application.dto.watermark.WatermarkedContentResult
import com.aicrafthub.lab.application.port.inbound.watermark.WatermarkUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RestController
import java.util.UUID
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse

@Tag(name = "Lab - Watermark", description = "디지털 워터마크 API")
@RestController
@RequestMapping("/api/v1/lab/watermark")
class WatermarkController(
    private val watermarkUseCase: WatermarkUseCase,
) {
    @Operation(summary = "워터마크 적용", description = "구매한 스킬 콘텐츠에 워터마크를 적용한다.")
    @SwaggerApiResponse(responseCode = "200", description = "적용 성공")
    @PostMapping("/apply")
    fun apply(
        @AuthenticationPrincipal currentUserId: UUID,
        @Valid @RequestBody request: ApplyWatermarkRequest,
    ): ApiResponse<WatermarkedContentResult> {
        val result = watermarkUseCase.applyWatermark(request.purchaseId, request.content, currentUserId)
        return ApiResponse.success(result)
    }

    @Operation(summary = "워터마크 검증", description = "콘텐츠에서 워터마크를 추출하여 구매자를 추적한다.")
    @SwaggerApiResponse(responseCode = "200", description = "검증 성공")
    @PostMapping("/verify")
    fun verify(
        @AuthenticationPrincipal currentUserId: UUID,
        @Valid @RequestBody request: VerifyWatermarkRequest,
    ): ApiResponse<WatermarkVerifyResult> {
        val result = watermarkUseCase.verifyWatermark(request.content)
        return ApiResponse.success(result)
    }
}
