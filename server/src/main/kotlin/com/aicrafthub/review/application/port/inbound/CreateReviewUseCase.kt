package com.aicrafthub.review.application.port.inbound

import com.aicrafthub.review.application.dto.CreateReviewCommand
import com.aicrafthub.review.application.dto.ReviewResult

/** 리뷰 작성 Input Port */
interface CreateReviewUseCase {
    fun execute(command: CreateReviewCommand): ReviewResult
}
