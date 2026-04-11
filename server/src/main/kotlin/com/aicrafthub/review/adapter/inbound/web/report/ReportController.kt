package com.aicrafthub.review.adapter.inbound.web.report

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.review.adapter.inbound.web.dto.report.CreateReportRequest
import com.aicrafthub.review.application.dto.report.CreateReportCommand
import com.aicrafthub.review.application.dto.report.ReportResult
import com.aicrafthub.review.application.port.inbound.report.CreateReportUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse

@Tag(name = "Report", description = "신고 API")
@RestController
@RequestMapping("/api/v1/reports")
class ReportController(
    private val createReportUseCase: CreateReportUseCase,
) {
    @Operation(summary = "스킬 신고", description = "게시된 스킬을 신고한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "201", description = "신고 성공")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createReport(
        @Valid @RequestBody request: CreateReportRequest,
        @AuthenticationPrincipal userId: UUID,
    ): ApiResponse<ReportResult> {
        val command =
            CreateReportCommand(
                reporterId = userId,
                skillId = request.skillId,
                reason = request.reason,
                description = request.description,
            )
        return ApiResponse.success(createReportUseCase.execute(command))
    }
}
