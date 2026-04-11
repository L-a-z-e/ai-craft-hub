package com.aicrafthub.review.adapter.inbound.web.dto.review

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.Size

@Schema(description = "리뷰 작성 요청")
data class CreateReviewRequest(
    @field:Schema(description = "평점 (1~5)", example = "5", minimum = "1", maximum = "5")
    @field:Min(1)
    @field:Max(5)
    val rating: Int,
    @field:Schema(description = "리뷰 코멘트 (최대 5000자)", example = "매우 유용한 스킬입니다")
    @field:Size(max = 5000)
    val comment: String? = null,
)

@Schema(description = "리뷰 수정 요청")
data class UpdateReviewRequest(
    @field:Schema(description = "평점 (1~5)", example = "4", minimum = "1", maximum = "5")
    @field:Min(1)
    @field:Max(5)
    val rating: Int,
    @field:Schema(description = "리뷰 코멘트 (최대 5000자)", example = "수정된 리뷰")
    @field:Size(max = 5000)
    val comment: String? = null,
)
