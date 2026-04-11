package com.aicrafthub.lab.adapter.inbound.web.harness

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.common.adapter.inbound.web.dto.PageResponse
import com.aicrafthub.lab.adapter.inbound.web.harness.dto.AddSkillRequest
import com.aicrafthub.lab.adapter.inbound.web.harness.dto.CreateHarnessRequest
import com.aicrafthub.lab.adapter.inbound.web.harness.dto.UpdateHarnessRequest
import com.aicrafthub.lab.application.dto.harness.HarnessDetailResult
import com.aicrafthub.lab.application.dto.harness.HarnessResult
import com.aicrafthub.lab.application.port.inbound.harness.HarnessUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.Parameter
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.RequestParam
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse

@Tag(name = "Lab - Harness", description = "스킬 조합 체계 API")
@RestController
@RequestMapping("/api/v1/lab/harnesses")
class HarnessController(
    private val harnessUseCase: HarnessUseCase,
) {
    @Operation(summary = "Harness 생성", description = "새 스킬 조합 체계를 생성한다.")
    @SwaggerApiResponse(responseCode = "201", description = "생성 성공")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun create(
        @AuthenticationPrincipal currentUserId: UUID,
        @Valid @RequestBody request: CreateHarnessRequest,
    ): ApiResponse<HarnessResult> {
        val result = harnessUseCase.create(request.name, request.description, currentUserId)
        return ApiResponse.success(result)
    }

    @Operation(summary = "공개 Harness 목록", description = "공개된 Harness 목록을 반환한다. 인증 불필요.")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping
    fun listPublic(
        @Parameter(description = "페이지") @RequestParam(defaultValue = "0") page: Int,
        @Parameter(description = "페이지 크기") @RequestParam(defaultValue = "20") size: Int,
    ): ApiResponse<PageResponse<HarnessResult>> {
        val result = harnessUseCase.getPublicHarnesses(page, size)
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

    @Operation(summary = "내 Harness 목록", description = "자신이 만든 Harness 목록을 반환한다.")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/mine")
    fun listMine(
        @AuthenticationPrincipal currentUserId: UUID,
        @Parameter(description = "페이지") @RequestParam(defaultValue = "0") page: Int,
        @Parameter(description = "페이지 크기") @RequestParam(defaultValue = "20") size: Int,
    ): ApiResponse<PageResponse<HarnessResult>> {
        val result = harnessUseCase.getMyHarnesses(currentUserId, page, size)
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

    @Operation(summary = "Harness 상세", description = "Harness 상세 정보와 스킬 바인딩을 반환한다. 비인증 시 PUBLISHED만 조회 가능.")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/{harnessId}")
    fun getDetail(
        @PathVariable harnessId: UUID,
        @AuthenticationPrincipal currentUserId: UUID?,
    ): ApiResponse<HarnessDetailResult> {
        val result = harnessUseCase.getById(harnessId, currentUserId)
        return ApiResponse.success(result)
    }

    @Operation(summary = "Harness 수정", description = "Harness 이름과 설명을 수정한다.")
    @SwaggerApiResponse(responseCode = "200", description = "수정 성공")
    @PutMapping("/{harnessId}")
    fun update(
        @PathVariable harnessId: UUID,
        @AuthenticationPrincipal currentUserId: UUID,
        @Valid @RequestBody request: UpdateHarnessRequest,
    ): ApiResponse<HarnessResult> {
        val result = harnessUseCase.update(harnessId, request.name, request.description, currentUserId)
        return ApiResponse.success(result)
    }

    @Operation(summary = "스킬 추가", description = "Harness에 스킬을 추가한다.")
    @SwaggerApiResponse(responseCode = "200", description = "추가 성공")
    @PostMapping("/{harnessId}/skills")
    fun addSkill(
        @PathVariable harnessId: UUID,
        @AuthenticationPrincipal currentUserId: UUID,
        @Valid @RequestBody request: AddSkillRequest,
    ): ApiResponse<HarnessDetailResult> {
        val result =
            harnessUseCase.addSkill(
                harnessId,
                request.skillId,
                request.orderIndex,
                request.configuration,
                currentUserId,
            )
        return ApiResponse.success(result)
    }

    @Operation(summary = "스킬 제거", description = "Harness에서 스킬을 제거한다.")
    @SwaggerApiResponse(responseCode = "200", description = "제거 성공")
    @DeleteMapping("/{harnessId}/skills/{skillId}")
    fun removeSkill(
        @PathVariable harnessId: UUID,
        @PathVariable skillId: UUID,
        @AuthenticationPrincipal currentUserId: UUID,
    ): ApiResponse<HarnessDetailResult> {
        val result = harnessUseCase.removeSkill(harnessId, skillId, currentUserId)
        return ApiResponse.success(result)
    }

    @Operation(summary = "Harness 발행", description = "Harness를 공개 발행한다.")
    @SwaggerApiResponse(responseCode = "200", description = "발행 성공")
    @PostMapping("/{harnessId}/publish")
    fun publish(
        @PathVariable harnessId: UUID,
        @AuthenticationPrincipal currentUserId: UUID,
    ): ApiResponse<HarnessResult> {
        val result = harnessUseCase.publish(harnessId, currentUserId)
        return ApiResponse.success(result)
    }

    @Operation(
        summary = "Harness 보관",
        description = "PUBLISHED 상태의 Harness를 ARCHIVED로 전환한다. 보관 후 공개 목록에서 제외되며 소유자만 조회 가능하다.",
    )
    @SwaggerApiResponse(responseCode = "204", description = "보관 성공")
    @SwaggerApiResponse(responseCode = "409", description = "PUBLISHED 상태가 아님")
    @PostMapping("/{harnessId}/archive")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun archive(
        @PathVariable harnessId: UUID,
        @AuthenticationPrincipal currentUserId: UUID,
    ) {
        harnessUseCase.archive(harnessId, currentUserId)
    }

    @Operation(summary = "Harness 삭제", description = "Harness를 삭제한다.")
    @SwaggerApiResponse(responseCode = "204", description = "삭제 성공")
    @DeleteMapping("/{harnessId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(
        @PathVariable harnessId: UUID,
        @AuthenticationPrincipal currentUserId: UUID,
    ) {
        harnessUseCase.delete(harnessId, currentUserId)
    }
}
