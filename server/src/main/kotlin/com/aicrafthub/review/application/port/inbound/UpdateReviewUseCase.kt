package com.aicrafthub.review.application.port.inbound

import com.aicrafthub.review.application.dto.ReviewResult
import com.aicrafthub.review.application.dto.UpdateReviewCommand

/** 리뷰 수정 Input Port */
interface UpdateReviewUseCase {
    fun execute(command: UpdateReviewCommand): ReviewResult
}
