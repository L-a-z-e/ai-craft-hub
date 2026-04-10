package com.aicrafthub.review.application.port.inbound.review

import java.util.UUID

/** 리뷰 삭제 Input Port */
interface DeleteReviewUseCase {
    fun execute(
        skillId: UUID,
        reviewId: UUID,
        reviewerId: UUID,
    )
}
