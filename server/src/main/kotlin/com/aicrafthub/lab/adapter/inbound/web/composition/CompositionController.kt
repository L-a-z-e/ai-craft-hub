package com.aicrafthub.lab.adapter.inbound.web.composition

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.lab.adapter.inbound.web.shared.dto.AnalyzeCompositionRequest
import com.aicrafthub.lab.application.port.inbound.composition.CompositionAnalysisUseCase
import com.aicrafthub.lab.application.port.outbound.composition.CompositionAnalysisResult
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

@Tag(name = "Lab - Composition", description = "스킬 조합 분석 API")
@RestController
@RequestMapping("/api/v1/lab/composition")
class CompositionController(
    private val compositionAnalysisUseCase: CompositionAnalysisUseCase,
) {
    @Operation(summary = "스킬 조합 분석", description = "여러 스킬의 시너지와 호환성을 AI로 분석한다.")
    @SwaggerApiResponse(responseCode = "200", description = "분석 성공")
    @PostMapping("/analyze")
    fun analyze(
        @AuthenticationPrincipal currentUserId: UUID,
        @Valid @RequestBody request: AnalyzeCompositionRequest,
    ): ApiResponse<CompositionAnalysisResult> {
        val result = compositionAnalysisUseCase.analyzeComposition(request.skillIds, currentUserId)
        return ApiResponse.success(result)
    }
}
