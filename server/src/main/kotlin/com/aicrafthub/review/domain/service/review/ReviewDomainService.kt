package com.aicrafthub.review.domain.service.review

import com.aicrafthub.review.domain.exception.SelfReviewException
import java.util.UUID

/**
 * 리뷰 도메인 서비스. 순수 비즈니스 규칙.
 */
class ReviewDomainService {
    /** 본인 스킬 리뷰 금지 */
    fun validateNotSelfReview(
        skillAuthorId: UUID,
        reviewerId: UUID,
    ) {
        if (skillAuthorId == reviewerId) {
            throw SelfReviewException()
        }
    }
}
