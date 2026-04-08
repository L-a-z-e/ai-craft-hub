package com.aicrafthub.review.adapter.outbound.persistence

import com.aicrafthub.review.domain.model.Rating
import com.aicrafthub.review.domain.model.ReviewId
import com.aicrafthub.review.domain.model.SkillReview
import java.util.UUID

/**
 * skillPublicId: skills.id(Long) → skills.public_id(UUID), Adapter에서 전달
 * reviewerPublicId: users.id(Long) → users.public_id(UUID), Adapter에서 전달
 */
object SkillReviewMapper {
    fun toDomain(
        entity: SkillReviewJpaEntity,
        skillPublicId: UUID,
        reviewerPublicId: UUID,
    ): SkillReview =
        SkillReview(
            id = ReviewId(entity.publicId),
            internalId = entity.id,
            skillId = skillPublicId,
            reviewerId = reviewerPublicId,
            rating = Rating(entity.rating.toInt()),
            comment = entity.comment,
            createdAt = entity.createdAt,
            updatedAt = entity.updatedAt,
        )

    fun toJpaEntity(
        domain: SkillReview,
        skillInternalId: Long,
        reviewerInternalId: Long,
    ): SkillReviewJpaEntity =
        SkillReviewJpaEntity(
            id = domain.internalId,
            publicId = domain.id.value,
            skillId = skillInternalId,
            reviewerId = reviewerInternalId,
            rating = domain.rating.value.toShort(),
            comment = domain.comment,
            createdAt = domain.createdAt,
            updatedAt = domain.updatedAt,
        )
}
