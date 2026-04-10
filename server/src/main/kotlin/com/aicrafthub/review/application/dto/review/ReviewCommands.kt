package com.aicrafthub.review.application.dto.review

import java.util.UUID

data class CreateReviewCommand(
    val skillId: UUID,
    val reviewerId: UUID,
    val rating: Int,
    val comment: String?,
)

data class UpdateReviewCommand(
    val skillId: UUID,
    val reviewId: UUID,
    val reviewerId: UUID,
    val rating: Int,
    val comment: String?,
)
