package com.aicrafthub.market.domain.model.shared

import com.aicrafthub.common.domain.model.ErrorCode

enum class MarketErrorCode(
    override val code: String,
    override val httpStatus: Int,
    override val message: String,
) : ErrorCode {
    LISTING_NOT_FOUND("MK-0001", 404, "Listing not found"),
    INVALID_SEARCH_CRITERIA("MK-0002", 400, "Invalid search criteria"),
    SKILL_NOT_PUBLISHED("MK-0003", 404, "Skill is not published"),
}
