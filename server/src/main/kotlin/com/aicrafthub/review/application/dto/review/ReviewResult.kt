package com.aicrafthub.review.application.dto.review

import com.aicrafthub.review.domain.model.review.SkillReview
import java.time.Instant
import java.util.UUID

data class ReviewResult(
    val id: UUID,
    val skillId: UUID,
    val reviewerId: UUID,
    val reviewerNickname: String?,
    val rating: Int,
    val comment: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        fun from(
            review: SkillReview,
            reviewerNickname: String? = null,
        ): ReviewResult =
            ReviewResult(
                id = review.id.value,
                skillId = review.skillId,
                reviewerId = review.reviewerId,
                reviewerNickname = reviewerNickname,
                rating = review.rating.value,
                comment = review.comment,
                createdAt = review.createdAt,
                updatedAt = review.updatedAt,
            )
    }
}
