package com.aicrafthub.review.application.port.inbound.review

import com.aicrafthub.review.application.dto.review.ReviewResult
import com.aicrafthub.review.application.dto.review.UpdateReviewCommand

/** 리뷰 수정 Input Port */
interface UpdateReviewUseCase {
    fun execute(command: UpdateReviewCommand): ReviewResult
}
