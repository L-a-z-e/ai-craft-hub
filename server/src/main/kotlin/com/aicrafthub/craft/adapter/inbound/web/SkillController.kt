package com.aicrafthub.craft.adapter.inbound.web

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.common.adapter.inbound.web.dto.PageResponse
import com.aicrafthub.craft.adapter.inbound.web.dto.CreateSkillRequest
import com.aicrafthub.craft.adapter.inbound.web.version.CreateVersionRequest
import com.aicrafthub.craft.adapter.inbound.web.dto.ExportResponse
import com.aicrafthub.craft.adapter.inbound.web.dto.ImportSkillMdRequest
import com.aicrafthub.craft.adapter.inbound.web.dto.SkillResponse
import com.aicrafthub.craft.adapter.inbound.web.dto.SkillSummaryResponse
import com.aicrafthub.craft.adapter.inbound.web.dto.SkillVersionResponse
import com.aicrafthub.craft.adapter.inbound.web.dto.UpdateSkillMdRequest
import com.aicrafthub.craft.adapter.inbound.web.dto.UpdateSkillRequest
import com.aicrafthub.craft.application.dto.ArchiveSkillCommand
import com.aicrafthub.craft.application.dto.CreateSkillCommand
import com.aicrafthub.craft.application.dto.CreateVersionCommand
import com.aicrafthub.craft.application.dto.ImportSkillMdCommand
import com.aicrafthub.craft.application.dto.PublishSkillCommand
import com.aicrafthub.craft.application.dto.UpdateSkillCommand
import com.aicrafthub.craft.application.dto.UpdateSkillMdCommand
import com.aicrafthub.craft.application.port.inbound.ArchiveSkillUseCase
import com.aicrafthub.craft.application.port.inbound.CreateSkillUseCase
import com.aicrafthub.craft.application.port.inbound.version.CreateVersionUseCase
import com.aicrafthub.craft.application.port.inbound.DeleteSkillUseCase
import com.aicrafthub.craft.application.port.inbound.ExportSkillMdUseCase
import com.aicrafthub.craft.application.port.inbound.GetSkillUseCase
import com.aicrafthub.craft.application.port.inbound.version.GetVersionsUseCase
import com.aicrafthub.craft.application.port.inbound.ImportSkillMdUseCase
import com.aicrafthub.craft.application.port.inbound.ListMySkillsUseCase
import com.aicrafthub.craft.application.port.inbound.PublishSkillUseCase
import com.aicrafthub.craft.application.port.inbound.UpdateSkillMdUseCase
import com.aicrafthub.craft.application.port.inbound.UpdateSkillUseCase
import io.swagger.v3.oas.annotations.Operation
import io.swagger.v3.oas.annotations.security.SecurityRequirement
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

/**
 * 스킬 CRUD, 게시/보관, 버전 관리, 임포트/익스포트 API.
 */
@Tag(name = "Skills", description = "스킬 관리 API")
@RestController
@RequestMapping("/api/v1/skills")
class SkillController(
    private val createSkillUseCase: CreateSkillUseCase,
    private val updateSkillUseCase: UpdateSkillUseCase,
    private val updateSkillMdUseCase: UpdateSkillMdUseCase,
    private val getSkillUseCase: GetSkillUseCase,
    private val listMySkillsUseCase: ListMySkillsUseCase,
    private val publishSkillUseCase: PublishSkillUseCase,
    private val archiveSkillUseCase: ArchiveSkillUseCase,
    private val deleteSkillUseCase: DeleteSkillUseCase,
    private val createVersionUseCase: CreateVersionUseCase,
    private val getVersionsUseCase: GetVersionsUseCase,
    private val importSkillMdUseCase: ImportSkillMdUseCase,
    private val exportSkillMdUseCase: ExportSkillMdUseCase,
) {
    @Operation(summary = "스킬 생성", description = "새 스킬을 DRAFT 상태로 생성한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "201", description = "생성 성공")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createSkill(
        @AuthenticationPrincipal userId: UUID,
        @Valid @RequestBody request: CreateSkillRequest,
    ): ApiResponse<SkillResponse> {
        val result =
            createSkillUseCase.create(
                command =
                    CreateSkillCommand(
                        title = request.title,
                        description = request.description,
                        categoryId = request.categoryId,
                        tags = request.tags,
                        license = request.license,
                        price = request.price,
                        previewContent = request.previewContent,
                        templateType = request.templateType,
                    ),
                authorId = userId,
            )
        return ApiResponse.success(SkillResponse.from(result))
    }

    @Operation(summary = "스킬 상세 조회 (공개)", description = "ID로 스킬을 조회한다. 인증 불필요.")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/{skillId}")
    fun getSkill(
        @PathVariable skillId: UUID,
    ): ApiResponse<SkillResponse> {
        val result = getSkillUseCase.getById(skillId)
        return ApiResponse.success(SkillResponse.from(result))
    }

    @Operation(summary = "내 스킬 상세 조회", description = "소유자 전용. DRAFT 포함 모든 상태 조회 가능.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/{skillId}/edit")
    fun getSkillForEdit(
        @AuthenticationPrincipal userId: UUID,
        @PathVariable skillId: UUID,
    ): ApiResponse<SkillResponse> {
        val result = getSkillUseCase.getByIdForOwner(skillId, userId)
        return ApiResponse.success(SkillResponse.from(result))
    }

    @Operation(summary = "내 스킬 목록 조회", description = "페이지네이션. status 필터 가능.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/me")
    fun listMySkills(
        @AuthenticationPrincipal userId: UUID,
        @RequestParam(required = false) status: String?,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
    ): ApiResponse<PageResponse<SkillSummaryResponse>> {
        val result = listMySkillsUseCase.listByAuthor(userId, status, page, size)
        return ApiResponse.success(
            PageResponse(
                items = result.items.map { SkillSummaryResponse.from(it) },
                page = result.page,
                size = result.size,
                totalElements = result.totalElements,
                totalPages = result.totalPages,
            ),
        )
    }

    @Operation(summary = "스킬 메타데이터 수정", description = "제목, 설명, 태그, 라이선스 등을 수정한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "200", description = "수정 성공")
    @PutMapping("/{skillId}")
    fun updateSkill(
        @AuthenticationPrincipal userId: UUID,
        @PathVariable skillId: UUID,
        @Valid @RequestBody request: UpdateSkillRequest,
    ): ApiResponse<SkillResponse> {
        val result =
            updateSkillUseCase.update(
                command =
                    UpdateSkillCommand(
                        skillId = skillId,
                        title = request.title,
                        description = request.description,
                        categoryId = request.categoryId,
                        tags = request.tags,
                        license = request.license,
                        price = request.price,
                        previewContent = request.previewContent,
                        thumbnailUrl = request.thumbnailUrl,
                    ),
                authorId = userId,
            )
        return ApiResponse.success(SkillResponse.from(result))
    }

    @Operation(summary = "SKILL.md 원본 수정", description = "SKILL.md 텍스트를 직접 수정한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "200", description = "수정 성공")
    @PutMapping("/{skillId}/skill-md")
    fun updateSkillMd(
        @AuthenticationPrincipal userId: UUID,
        @PathVariable skillId: UUID,
        @Valid @RequestBody request: UpdateSkillMdRequest,
    ): ApiResponse<SkillResponse> {
        val result =
            updateSkillMdUseCase.updateSkillMd(
                command =
                    UpdateSkillMdCommand(
                        skillId = skillId,
                        content = request.content,
                    ),
                authorId = userId,
            )
        return ApiResponse.success(SkillResponse.from(result))
    }

    @Operation(summary = "스킬 게시", description = "DRAFT -> PUBLISHED. 게시 요구사항을 검증한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "200", description = "게시 성공")
    @PostMapping("/{skillId}/publish")
    fun publishSkill(
        @AuthenticationPrincipal userId: UUID,
        @PathVariable skillId: UUID,
    ): ApiResponse<SkillResponse> {
        val result =
            publishSkillUseCase.publish(
                command = PublishSkillCommand(skillId = skillId),
                authorId = userId,
            )
        return ApiResponse.success(SkillResponse.from(result))
    }

    @Operation(summary = "스킬 보관", description = "PUBLISHED -> ARCHIVED.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "200", description = "보관 성공")
    @PostMapping("/{skillId}/archive")
    fun archiveSkill(
        @AuthenticationPrincipal userId: UUID,
        @PathVariable skillId: UUID,
    ): ApiResponse<SkillResponse> {
        val result =
            archiveSkillUseCase.archive(
                command = ArchiveSkillCommand(skillId = skillId),
                authorId = userId,
            )
        return ApiResponse.success(SkillResponse.from(result))
    }

    @Operation(summary = "스킬 삭제", description = "DRAFT 상태의 스킬만 삭제 가능. PUBLISHED/ARCHIVED는 409 Conflict.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "204", description = "삭제 성공")
    @DeleteMapping("/{skillId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteSkill(
        @AuthenticationPrincipal userId: UUID,
        @PathVariable skillId: UUID,
    ): ApiResponse<Nothing> {
        deleteSkillUseCase.delete(skillId, userId)
        return ApiResponse.success()
    }

    @Operation(summary = "스킬 버전 생성", description = "수동으로 버전을 증가시킨다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "201", description = "버전 생성 성공")
    @PostMapping("/{skillId}/versions")
    @ResponseStatus(HttpStatus.CREATED)
    fun createVersion(
        @AuthenticationPrincipal userId: UUID,
        @PathVariable skillId: UUID,
        @Valid @RequestBody request: CreateVersionRequest,
    ): ApiResponse<SkillVersionResponse> {
        val result =
            createVersionUseCase.createVersion(
                command =
                    CreateVersionCommand(
                        skillId = skillId,
                        changelog = request.changelog,
                        bumpType = request.bumpType,
                    ),
                authorId = userId,
            )
        return ApiResponse.success(SkillVersionResponse.from(result))
    }

    @Operation(summary = "스킬 버전 이력 조회", description = "스킬의 모든 버전을 조회한다. 인증 불필요.")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/{skillId}/versions")
    fun getVersions(
        @PathVariable skillId: UUID,
    ): ApiResponse<List<SkillVersionResponse>> {
        val results = getVersionsUseCase.getVersions(skillId)
        return ApiResponse.success(results.map { SkillVersionResponse.from(it) })
    }

    @Operation(summary = "SKILL.md 임포트", description = "SKILL.md 텍스트를 파싱하여 새 스킬을 생성한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "201", description = "임포트 성공")
    @PostMapping("/import")
    @ResponseStatus(HttpStatus.CREATED)
    fun importSkillMd(
        @AuthenticationPrincipal userId: UUID,
        @Valid @RequestBody request: ImportSkillMdRequest,
    ): ApiResponse<SkillResponse> {
        val result =
            importSkillMdUseCase.importSkillMd(
                command = ImportSkillMdCommand(content = request.content),
                authorId = userId,
            )
        return ApiResponse.success(SkillResponse.from(result))
    }

    @Operation(summary = "SKILL.md 익스포트", description = "스킬을 SKILL.md 포맷으로 내보낸다. 인증 불필요.")
    @SwaggerApiResponse(responseCode = "200", description = "익스포트 성공")
    @GetMapping("/{skillId}/export")
    fun exportSkillMd(
        @PathVariable skillId: UUID,
    ): ApiResponse<ExportResponse> {
        val result = exportSkillMdUseCase.exportSkillMd(skillId)
        return ApiResponse.success(ExportResponse.from(result))
    }
}
