package com.aicrafthub.community.adapter.inbound.web.discussion

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.common.adapter.inbound.web.dto.PageResponse
import com.aicrafthub.community.adapter.inbound.web.discussion.dto.CreateDiscussionRequest
import com.aicrafthub.community.adapter.inbound.web.discussion.dto.CreateReplyRequest
import com.aicrafthub.community.adapter.inbound.web.discussion.dto.UpdateDiscussionRequest
import com.aicrafthub.community.application.dto.shared.DiscussionDetailResult
import com.aicrafthub.community.application.dto.shared.DiscussionSummaryResult
import com.aicrafthub.community.application.port.inbound.discussion.DiscussionUseCase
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

@Tag(name = "Community", description = "커뮤니티 디스커션 API")
@RestController
@RequestMapping("/api/v1/community/skills/{skillId}/discussions")
class DiscussionController(
    private val discussionUseCase: DiscussionUseCase,
) {
    @Operation(summary = "질문 작성", description = "스킬에 새 질문을 작성한다.")
    @SwaggerApiResponse(responseCode = "201", description = "질문 작성 성공")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createQuestion(
        @PathVariable skillId: UUID,
        @AuthenticationPrincipal currentUserId: UUID,
        @Valid @RequestBody request: CreateDiscussionRequest,
    ): ApiResponse<DiscussionDetailResult> {
        val result = discussionUseCase.createQuestion(skillId, currentUserId, request.title, request.content)
        return ApiResponse.success(result)
    }

    @Operation(summary = "답변 작성", description = "질문에 답변을 작성한다.")
    @SwaggerApiResponse(responseCode = "201", description = "답변 작성 성공")
    @PostMapping("/{discussionId}/replies")
    @ResponseStatus(HttpStatus.CREATED)
    fun createReply(
        @PathVariable skillId: UUID,
        @PathVariable discussionId: UUID,
        @AuthenticationPrincipal currentUserId: UUID,
        @Valid @RequestBody request: CreateReplyRequest,
    ): ApiResponse<DiscussionDetailResult> {
        val result = discussionUseCase.createReply(skillId, discussionId, currentUserId, request.content)
        return ApiResponse.success(result)
    }

    @Operation(summary = "질문 목록 조회", description = "스킬의 질문 목록을 반환한다. 인증 불필요.")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping
    fun getQuestions(
        @PathVariable skillId: UUID,
        @Parameter(description = "페이지") @RequestParam(defaultValue = "0") page: Int,
        @Parameter(description = "페이지 크기") @RequestParam(defaultValue = "20") size: Int,
    ): ApiResponse<PageResponse<DiscussionSummaryResult>> {
        val result = discussionUseCase.getQuestions(skillId, page, size)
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

    @Operation(summary = "질문 상세 + 답변", description = "질문과 답변 목록을 반환한다. 인증 불필요.")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping("/{discussionId}")
    fun getDetail(
        @PathVariable skillId: UUID,
        @PathVariable discussionId: UUID,
    ): ApiResponse<DiscussionDetailResult> {
        val result = discussionUseCase.getDetail(skillId, discussionId)
        return ApiResponse.success(result)
    }

    @Operation(summary = "디스커션 수정", description = "본인의 디스커션을 수정한다.")
    @SwaggerApiResponse(responseCode = "200", description = "수정 성공")
    @PutMapping("/{discussionId}")
    fun update(
        @PathVariable skillId: UUID,
        @PathVariable discussionId: UUID,
        @AuthenticationPrincipal currentUserId: UUID,
        @Valid @RequestBody request: UpdateDiscussionRequest,
    ): ApiResponse<DiscussionDetailResult> {
        val result = discussionUseCase.update(discussionId, currentUserId, request.content)
        return ApiResponse.success(result)
    }

    @Operation(summary = "디스커션 삭제", description = "본인의 디스커션을 삭제한다.")
    @SwaggerApiResponse(responseCode = "204", description = "삭제 성공")
    @DeleteMapping("/{discussionId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun delete(
        @PathVariable skillId: UUID,
        @PathVariable discussionId: UUID,
        @AuthenticationPrincipal currentUserId: UUID,
    ) {
        discussionUseCase.delete(discussionId, currentUserId)
    }

    @Operation(summary = "답변 채택", description = "스킬 작성자가 답변을 채택한다.")
    @SwaggerApiResponse(responseCode = "204", description = "채택 성공")
    @PostMapping("/{discussionId}/accept")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun acceptAnswer(
        @PathVariable skillId: UUID,
        @PathVariable discussionId: UUID,
        @AuthenticationPrincipal currentUserId: UUID,
    ) {
        discussionUseCase.acceptAnswer(discussionId, currentUserId)
    }

    @Operation(summary = "답변 채택 해제", description = "스킬 작성자가 채택된 답변을 해제한다.")
    @SwaggerApiResponse(responseCode = "204", description = "채택 해제 성공")
    @DeleteMapping("/{discussionId}/accept")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun cancelAccept(
        @PathVariable skillId: UUID,
        @PathVariable discussionId: UUID,
        @AuthenticationPrincipal currentUserId: UUID,
    ) {
        discussionUseCase.cancelAccept(discussionId, currentUserId)
    }
}
