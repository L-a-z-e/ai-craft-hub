package com.aicrafthub.review.application.port.outbound.review

import java.util.UUID

/** 스킬 평점/리뷰수 업데이트 포트 */
interface SkillRatingUpdatePort {
    /** DB에서 직접 집계하여 avg_rating/review_count 갱신 (동시성 안전) */
    fun recalculateFromDb(skillId: UUID)
}
