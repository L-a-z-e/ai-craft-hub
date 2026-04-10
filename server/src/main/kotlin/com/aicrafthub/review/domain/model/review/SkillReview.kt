package com.aicrafthub.review.domain.model.review

import com.aicrafthub.common.domain.model.BaseEntity
import java.time.Instant
import java.util.UUID

/**
 * 스킬 리뷰. 스킬당 사용자 1개만 작성 가능.
 */
class SkillReview(
    id: ReviewId,
    val internalId: Long = 0L,
    val skillId: UUID,
    val reviewerId: UUID,
    val rating: Rating,
    val comment: String?,
    createdAt: Instant = Instant.now(),
    updatedAt: Instant = Instant.now(),
) : BaseEntity<ReviewId>(id, createdAt, updatedAt) {
    /** 리뷰 수정 (새 인스턴스 반환) */
    fun update(
        rating: Rating,
        comment: String?,
    ): SkillReview =
        SkillReview(
            id = id,
            internalId = internalId,
            skillId = skillId,
            reviewerId = reviewerId,
            rating = rating,
            comment = comment,
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )

    companion object {
        fun create(
            skillId: UUID,
            reviewerId: UUID,
            rating: Int,
            comment: String?,
        ): SkillReview =
            SkillReview(
                id = ReviewId.generate(),
                skillId = skillId,
                reviewerId = reviewerId,
                rating = Rating(rating),
                comment = comment,
            )
    }
}
