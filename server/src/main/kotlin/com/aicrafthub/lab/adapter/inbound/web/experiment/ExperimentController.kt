package com.aicrafthub.lab.adapter.inbound.web.experiment

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.common.adapter.inbound.web.dto.PageResponse
import com.aicrafthub.lab.adapter.inbound.web.experiment.dto.CompleteExperimentRequest
import com.aicrafthub.lab.adapter.inbound.web.experiment.dto.CreateExperimentRequest
import com.aicrafthub.lab.application.dto.experiment.ExperimentMetricsResult
import com.aicrafthub.lab.application.dto.experiment.ExperimentResult
import com.aicrafthub.lab.application.dto.experiment.VariantAssignmentResult
import com.aicrafthub.lab.application.port.inbound.experiment.ExperimentUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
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

@Tag(name = "Lab - Experiment", description = "A/B 테스트 API")
@RestController
@RequestMapping("/api/v1/lab/experiments")
class ExperimentController(
    private val experimentUseCase: ExperimentUseCase,
) {
    @Operation(summary = "실험 생성", description = "A/B 테스트 실험을 생성한다.")
    @SwaggerApiResponse(responseCode = "201", description = "생성 성공")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @AuthenticationPrincipal currentUserId: UUID,
        @Valid @RequestBody request: CreateExperimentRequest,
    ): ApiResponse<ExperimentResult> {
        val result =
            experimentUseCase.create(
                name = request.name,
                description = request.description,
                variantASkillId = request.variantASkillId,
                variantBSkillId = request.variantBSkillId,
                trafficPercentageA = request.trafficPercentageA,
                userId = currentUserId,
            )
        return ApiResponse.success(result)
    }

    @Operation(summary = "내 실험 목록", description = "자신의 실험 목록을 반환한다.")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/mine")
    fun listMine(
        @AuthenticationPrincipal currentUserId: UUID,
        @Parameter(description = "페이지") @RequestParam(defaultValue = "0") page: Int,
        @Parameter(description = "페이지 크기") @RequestParam(defaultValue = "20") size: Int,
    ): ApiResponse<PageResponse<ExperimentResult>> {
        val result = experimentUseCase.getMyExperiments(currentUserId, page, size)
        return ApiResponse.success(
            PageResponse(
                items = result.items,
                page = page,
                size = size,
                totalElements = result.totalElements,
                totalPages = result.totalPages,
            ),
        )
    }

    @Operation(summary = "실험 상세", description = "실험 상세 정보를 반환한다. 소유자만 조회 가능.")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/{experimentId}")
    fun getDetail(
        @PathVariable experimentId: UUID,
        @AuthenticationPrincipal currentUserId: UUID,
    ): ApiResponse<ExperimentResult> {
        val result = experimentUseCase.getById(experimentId, currentUserId)
        return ApiResponse.success(result)
    }

    @Operation(summary = "실험 메트릭", description = "실험의 변형별 성과 메트릭을 반환한다.")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/{experimentId}/metrics")
    fun getMetrics(
        @PathVariable experimentId: UUID,
        @AuthenticationPrincipal currentUserId: UUID,
    ): ApiResponse<ExperimentMetricsResult> {
        val result = experimentUseCase.getMetrics(experimentId, currentUserId)
        return ApiResponse.success(result)
    }

    @Operation(summary = "실험 시작", description = "DRAFT 상태의 실험을 시작한다.")
    @SwaggerApiResponse(responseCode = "200", description = "시작 성공")
    @PostMapping("/{experimentId}/start")
    fun start(
        @PathVariable experimentId: UUID,
        @AuthenticationPrincipal currentUserId: UUID,
    ): ApiResponse<ExperimentResult> {
        val result = experimentUseCase.start(experimentId, currentUserId)
        return ApiResponse.success(result)
    }

    @Operation(summary = "실험 완료", description = "실험을 완료하고 우승 변형을 지정한다.")
    @SwaggerApiResponse(responseCode = "200", description = "완료 성공")
    @PostMapping("/{experimentId}/complete")
    fun complete(
        @PathVariable experimentId: UUID,
        @AuthenticationPrincipal currentUserId: UUID,
        @Valid @RequestBody request: CompleteExperimentRequest,
    ): ApiResponse<ExperimentResult> {
        val result = experimentUseCase.complete(experimentId, request.winnerVariantId, currentUserId)
        return ApiResponse.success(result)
    }

    @Operation(summary = "실험 취소", description = "실험을 취소한다.")
    @SwaggerApiResponse(responseCode = "200", description = "취소 성공")
    @PostMapping("/{experimentId}/cancel")
    fun cancel(
        @PathVariable experimentId: UUID,
        @AuthenticationPrincipal currentUserId: UUID,
    ): ApiResponse<ExperimentResult> {
        val result = experimentUseCase.cancel(experimentId, currentUserId)
        return ApiResponse.success(result)
    }

    @Operation(summary = "변형 배정", description = "사용자에게 실험 변형을 배정한다.")
    @SwaggerApiResponse(responseCode = "200", description = "배정 성공")
    @GetMapping("/{experimentId}/assign")
    fun assignVariant(
        @PathVariable experimentId: UUID,
        @AuthenticationPrincipal currentUserId: UUID,
    ): ApiResponse<VariantAssignmentResult> {
        val result = experimentUseCase.assignVariant(experimentId, currentUserId)
        return ApiResponse.success(result)
    }
}
