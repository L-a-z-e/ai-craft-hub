package com.aicrafthub.common.domain.model

enum class CommonErrorCode(
    override val code: String,
    override val httpStatus: Int,
    override val message: String,
) : ErrorCode {
    INTERNAL_ERROR("CM-0001", 500, "Internal server error"),
    INVALID_INPUT("CM-0002", 400, "Invalid input"),
    RESOURCE_NOT_FOUND("CM-0003", 404, "Resource not found"),
    METHOD_NOT_ALLOWED("CM-0004", 405, "Method not allowed"),
    ACCESS_DENIED("CM-0005", 403, "Access denied"),
    RATE_LIMIT_EXCEEDED("CM-0006", 429, "Too many requests"),
    UNAUTHORIZED("CM-0007", 401, "Authentication required"),
    MOBILE_API_KEY_INVALID("CM-0008", 401, "Invalid or missing mobile API key"),
}
