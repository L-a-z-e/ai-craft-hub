package com.aicrafthub.review.domain.model.shared

import com.aicrafthub.common.domain.model.ErrorCode

enum class ReviewErrorCode(
    override val code: String,
    override val httpStatus: Int,
    override val message: String,
) : ErrorCode {
    REVIEW_NOT_FOUND("RV-0001", 404, "Review not found"),
    DUPLICATE_REVIEW("RV-0002", 409, "Already reviewed this skill"),
    SELF_REVIEW_NOT_ALLOWED("RV-0003", 403, "Cannot review your own skill"),
    REVIEW_PERMISSION_DENIED("RV-0004", 403, "No permission to modify this review"),
    INVALID_RATING("RV-0005", 400, "Rating must be between 1 and 5"),
    REPORT_NOT_FOUND("RP-0001", 404, "Report not found"),
    INVALID_REPORT_REASON("RP-0002", 400, "Invalid report reason"),
    SKILL_NOT_PUBLISHED("RV-0006", 404, "Skill is not published"),
    SKILL_NOT_FOUND("RV-0007", 404, "Skill not found"),
}
