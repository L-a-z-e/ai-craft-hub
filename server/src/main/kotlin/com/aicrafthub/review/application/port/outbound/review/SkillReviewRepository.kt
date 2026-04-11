package com.aicrafthub.review.application.port.outbound.review

import com.aicrafthub.review.domain.model.review.ReviewId
import com.aicrafthub.review.domain.model.review.SkillReview
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import java.util.UUID

/** 리뷰 저장소 Output Port */
interface SkillReviewRepository {
    fun save(review: SkillReview): SkillReview

    fun findById(id: ReviewId): SkillReview?

    fun findBySkillId(
        skillId: UUID,
        pageable: Pageable,
    ): Page<SkillReview>

    fun findAllBySkillId(skillId: UUID): List<SkillReview>

    fun existsBySkillIdAndReviewerId(
        skillId: UUID,
        reviewerId: UUID,
    ): Boolean

    fun delete(review: SkillReview)
}
