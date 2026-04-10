package com.aicrafthub.review.adapter.inbound.web.dto.review

import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "리뷰 작성 요청")
data class CreateReviewRequest(
    @Schema(description = "평점 (1~5)", example = "5", minimum = "1", maximum = "5")
    val rating: Int,
    @Schema(description = "리뷰 코멘트", example = "매우 유용한 스킬입니다")
    val comment: String? = null,
)

@Schema(description = "리뷰 수정 요청")
data class UpdateReviewRequest(
    @Schema(description = "평점 (1~5)", example = "4", minimum = "1", maximum = "5")
    val rating: Int,
    @Schema(description = "리뷰 코멘트", example = "수정된 리뷰")
    val comment: String? = null,
)
