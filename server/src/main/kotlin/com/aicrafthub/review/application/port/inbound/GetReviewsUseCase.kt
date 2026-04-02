package com.aicrafthub.review.application.port.inbound

import com.aicrafthub.review.application.dto.ReviewResult
import org.springframework.data.domain.Page
import java.util.UUID

/** 리뷰 목록 조회 Input Port */
interface GetReviewsUseCase {
    fun getBySkillId(
        skillId: UUID,
        page: Int,
        size: Int,
    ): Page<ReviewResult>
}
