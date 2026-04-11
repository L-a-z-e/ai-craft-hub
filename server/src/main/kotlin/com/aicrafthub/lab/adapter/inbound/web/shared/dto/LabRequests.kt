package com.aicrafthub.lab.adapter.inbound.web.shared.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.util.UUID

@Schema(description = "스킬 조합 분석 요청")
data class AnalyzeCompositionRequest(
    @field:Size(min = 2, max = 10)
    @Schema(description = "분석할 스킬 ID 목록 (2~10개)")
    val skillIds: List<UUID>,
)

@Schema(description = "워터마크 적용 요청")
data class ApplyWatermarkRequest(
    @Schema(description = "구매 ID")
    val purchaseId: UUID,
    @field:NotBlank
    @field:Size(max = 50000)
    @Schema(description = "워터마크를 적용할 콘텐츠")
    val content: String,
)

@Schema(description = "워터마크 검증 요청")
data class VerifyWatermarkRequest(
    @field:NotBlank
    @field:Size(max = 50000)
    @Schema(description = "검증할 콘텐츠")
    val content: String,
)
