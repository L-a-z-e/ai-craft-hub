package com.aicrafthub.review.adapter.outbound.persistence

import com.aicrafthub.review.domain.model.Rating
import com.aicrafthub.review.domain.model.ReviewId
import com.aicrafthub.review.domain.model.SkillReview

object SkillReviewMapper {
    fun toDomain(entity: SkillReviewJpaEntity): SkillReview =
        SkillReview(
            id = ReviewId(entity.id),
            skillId = entity.skillId,
            reviewerId = entity.reviewerId,
            rating = Rating(entity.rating.toInt()),
            comment = entity.comment,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
        )

    fun toJpaEntity(domain: SkillReview): SkillReviewJpaEntity =
        SkillReviewJpaEntity(
            id = domain.id.value,
            skillId = domain.skillId,
            reviewerId = domain.reviewerId,
            rating = domain.rating.value.toShort(),
            comment = domain.comment,
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt,
        )
}
