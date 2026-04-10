package com.aicrafthub.review.adapter.outbound.persistence.review

import com.aicrafthub.review.domain.model.review.Rating
import com.aicrafthub.review.domain.model.review.ReviewId
import com.aicrafthub.review.domain.model.review.SkillReview
import org.springframework.stereotype.Component
import java.util.UUID

/**
 * 스킬 리뷰 JPA 엔티티 ↔ 도메인 모델 변환.
 * skillPublicId: skills.id(Long) → skills.public_id(UUID), Adapter에서 전달
 * reviewerPublicId: users.id(Long) → users.public_id(UUID), Adapter에서 전달
 */
@Component
class SkillReviewMapper {
    fun SkillReviewJpaEntity.toDomain(
        skillPublicId: UUID,
        reviewerPublicId: UUID,
    ): SkillReview =
        SkillReview(
            id = ReviewId(publicId),
            internalId = id,
            skillId = skillPublicId,
            reviewerId = reviewerPublicId,
            rating = Rating(rating.toInt()),
            comment = comment,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )

    fun SkillReview.toJpaEntity(
        skillInternalId: Long,
        reviewerInternalId: Long,
    ): SkillReviewJpaEntity =
        SkillReviewJpaEntity(
            id = internalId,
            publicId = id.value,
            skillId = skillInternalId,
            reviewerId = reviewerInternalId,
            rating = rating.value.toShort(),
            comment = comment,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )
}
