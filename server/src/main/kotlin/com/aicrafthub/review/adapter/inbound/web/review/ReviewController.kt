package com.aicrafthub.review.adapter.inbound.web.review

import com.aicrafthub.common.adapter.inbound.web.dto.ApiResponse
import com.aicrafthub.common.adapter.inbound.web.dto.PageResponse
import com.aicrafthub.review.adapter.inbound.web.dto.review.CreateReviewRequest
import com.aicrafthub.review.adapter.inbound.web.dto.review.UpdateReviewRequest
import com.aicrafthub.review.application.dto.review.CreateReviewCommand
import com.aicrafthub.review.application.dto.review.ReviewResult
import com.aicrafthub.review.application.dto.review.UpdateReviewCommand
import com.aicrafthub.review.application.port.inbound.review.CreateReviewUseCase
import com.aicrafthub.review.application.port.inbound.review.DeleteReviewUseCase
import com.aicrafthub.review.application.port.inbound.review.GetReviewsUseCase
import com.aicrafthub.review.application.port.inbound.review.UpdateReviewUseCase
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

@Tag(name = "Review", description = "스킬 리뷰 API")
@RestController
@RequestMapping("/api/v1/skills/{skillId}/reviews")
class ReviewController(
    private val createReviewUseCase: CreateReviewUseCase,
    private val getReviewsUseCase: GetReviewsUseCase,
    private val updateReviewUseCase: UpdateReviewUseCase,
    private val deleteReviewUseCase: DeleteReviewUseCase,
) {
    @Operation(summary = "리뷰 목록 조회", description = "스킬의 리뷰를 조회한다. 인증 불필요.")
    @SwaggerApiResponse(responseCode = "200", description = "조회 성공")
    @GetMapping
    fun getReviews(
        @PathVariable skillId: UUID,
        @RequestParam(defaultValue = "0") page: Int,
        @RequestParam(defaultValue = "20") size: Int,
    ): ApiResponse<PageResponse<ReviewResult>> {
        val result = getReviewsUseCase.getBySkillId(skillId, page, size)
        return ApiResponse.success(
            PageResponse(
                items = result.content,
                page = result.number,
                size = result.size,
                totalElements = result.totalElements,
                totalPages = result.totalPages,
            ),
        )
    }

    @Operation(summary = "리뷰 작성", description = "스킬에 리뷰를 작성한다. 스킬당 1개만 가능.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "201", description = "작성 성공")
    @PostMapping
    @ResponseStatus(HttpStatus.CREATED)
    fun createReview(
        @PathVariable skillId: UUID,
        @Valid @RequestBody request: CreateReviewRequest,
        @AuthenticationPrincipal userId: UUID,
    ): ApiResponse<ReviewResult> {
        val command =
            CreateReviewCommand(
                skillId = skillId,
                reviewerId = userId,
                rating = request.rating,
                comment = request.comment,
            )
        return ApiResponse.success(createReviewUseCase.execute(command))
    }

    @Operation(summary = "리뷰 수정", description = "본인의 리뷰를 수정한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "200", description = "수정 성공")
    @PutMapping("/{reviewId}")
    fun updateReview(
        @PathVariable skillId: UUID,
        @PathVariable reviewId: UUID,
        @Valid @RequestBody request: UpdateReviewRequest,
        @AuthenticationPrincipal userId: UUID,
    ): ApiResponse<ReviewResult> {
        val command =
            UpdateReviewCommand(
                skillId = skillId,
                reviewId = reviewId,
                reviewerId = userId,
                rating = request.rating,
                comment = request.comment,
            )
        return ApiResponse.success(updateReviewUseCase.execute(command))
    }

    @Operation(summary = "리뷰 삭제", description = "본인의 리뷰를 삭제한다.")
    @SecurityRequirement(name = "bearerAuth")
    @SwaggerApiResponse(responseCode = "204", description = "삭제 성공")
    @DeleteMapping("/{reviewId}")
    @ResponseStatus(HttpStatus.NO_CONTENT)
    fun deleteReview(
        @PathVariable skillId: UUID,
        @PathVariable reviewId: UUID,
        @AuthenticationPrincipal userId: UUID,
    ): ApiResponse<Nothing> {
        deleteReviewUseCase.execute(skillId, reviewId, userId)
        return ApiResponse.success()
    }
}
