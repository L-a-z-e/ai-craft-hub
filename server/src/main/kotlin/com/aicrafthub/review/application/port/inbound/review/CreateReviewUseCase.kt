package com.aicrafthub.review.application.port.inbound.review

import com.aicrafthub.review.application.dto.review.CreateReviewCommand
import com.aicrafthub.review.application.dto.review.ReviewResult

/** 리뷰 작성 Input Port */
interface CreateReviewUseCase {
    fun execute(command: CreateReviewCommand): ReviewResult
}
