package com.aicrafthub.craft.adapter.inbound.web

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.craft.adapter.inbound.web.dto.CreateComponentRequest
import com.aicrafthub.craft.adapter.inbound.web.dto.ReorderComponentsRequest
import com.aicrafthub.craft.adapter.inbound.web.dto.SkillComponentResponse
import com.aicrafthub.craft.adapter.inbound.web.dto.UpdateComponentRequest
import com.aicrafthub.craft.application.dto.CreateComponentCommand
import com.aicrafthub.craft.application.dto.ReorderComponentsCommand
import com.aicrafthub.craft.application.dto.UpdateComponentCommand
import com.aicrafthub.craft.application.port.inbound.ManageComponentUseCase
import com.aicrafthub.craft.application.port.inbound.ReorderComponentsUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
import io.swagger.v3.oas.annotations.tags.Tag
import jakarta.validation.Valid
import org.springframework.http.HttpStatus
import org.springframework.security.core.annotation.AuthenticationPrincipal
import org.springframework.web.bind.annotation.DeleteMapping
import org.springframework.web.bind.annotation.GetMapping
import org.springframework.web.bind.annotation.PatchMapping
import org.springframework.web.bind.annotation.PathVariable
import org.springframework.web.bind.annotation.PostMapping
import org.springframework.web.bind.annotation.PutMapping
import org.springframework.web.bind.annotation.RequestBody
import org.springframework.web.bind.annotation.RequestMapping
import org.springframework.web.bind.annotation.ResponseStatus
import org.springframework.web.bind.annotation.RestController
import java.util.UUID
import io.swagger.v3.oas.annotations.responses.ApiResponse as SwaggerApiResponse

/**
 * 스킬 컴포넌트 CRUD API.
 */
@Tag(name = "Skill Components", description = "스킬 컴포넌트 관리 API")
@RestController
@RequestMapping("/api/v1/skills/{skillId}/components")
class SkillComponentController(
    private val manageComponentUseCase: ManageComponentUseCase,
    private val reorderComponentsUseCase: ReorderComponentsUseCase,
) {
    @Operation(summary = "컴포넌트 목록 조회", description = "스킬의 모든 컴포넌트를 조회한다. 인증 불필요.")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping
    fun getComponents(
        @PathVariable skillId: UUID,
    ): ApiResponse<List<SkillComponentResponse>> {
        val results = manageComponentUseCase.getComponents(skillId)
        return ApiResponse.success(results.map { SkillComponentResponse.from(it) })
    }

    @Operation(summary = "컴포넌트 추가", description = "스킬에 새 컴포넌트를 추가한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "201", description = "생성 성공")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createComponent(
        @AuthenticationPrincipal userId: UUID,
        @PathVariable skillId: UUID,
        @Valid @RequestBody request: CreateComponentRequest,
    ): ApiResponse<SkillComponentResponse> {
        val result =
            manageComponentUseCase.createComponent(
                command =
                    CreateComponentCommand(
                        skillId = skillId,
                        type = request.type,
                        content = request.content,
                        orderIndex = request.orderIndex,
                    ),
                authorId = userId,
            )
        return ApiResponse.success(SkillComponentResponse.from(result))
    }

    @Operation(summary = "컴포넌트 수정", description = "컴포넌트의 내용이나 순서를 수정한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "200", description = "수정 성공")
    @PutMapping("/{componentId}")
    fun updateComponent(
        @AuthenticationPrincipal userId: UUID,
        @PathVariable skillId: UUID,
        @PathVariable componentId: UUID,
        @Valid @RequestBody request: UpdateComponentRequest,
    ): ApiResponse<SkillComponentResponse> {
        val result =
            manageComponentUseCase.updateComponent(
                command =
                    UpdateComponentCommand(
                        componentId = componentId,
                        content = request.content,
                        orderIndex = request.orderIndex,
                    ),
                authorId = userId,
            )
        return ApiResponse.success(SkillComponentResponse.from(result))
    }

    @Operation(summary = "컴포넌트 삭제", description = "컴포넌트를 삭제한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "204", description = "삭제 성공")
    @DeleteMapping("/{componentId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteComponent(
        @AuthenticationPrincipal userId: UUID,
        @PathVariable skillId: UUID,
        @PathVariable componentId: UUID,
    ): ApiResponse<Nothing> {
        manageComponentUseCase.deleteComponent(componentId, userId)
        return ApiResponse.success()
    }

    @Operation(summary = "컴포넌트 순서 변경", description = "componentIds 순서대로 컴포넌트의 order_index를 재할당한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "200", description = "순서 변경 성공")
    @PatchMapping("/order")
    fun reorderComponents(
        @AuthenticationPrincipal userId: UUID,
        @PathVariable skillId: UUID,
        @Valid @RequestBody request: ReorderComponentsRequest,
    ): ApiResponse<List<SkillComponentResponse>> {
        val results =
            reorderComponentsUseCase.reorder(
                ReorderComponentsCommand(
                    skillId = skillId,
                    authorId = userId,
                    componentIds = request.componentIds,
                ),
            )
        return ApiResponse.success(results.map { SkillComponentResponse.from(it) })
    }
}
