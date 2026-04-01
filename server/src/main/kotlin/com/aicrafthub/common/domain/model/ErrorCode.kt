package com.aicrafthub.common.domain.model

/**
 * 중앙화된 에러 코드. packages/shared의 ErrorPrefix 규칙을 따른다.
 *
 * 형식: {모듈_접두사}-{번호}
 * - CM: Common, AU: Auth, CR: Craft, MK: Market, RV: Review, AI: AI
 *
 * [httpStatus]는 domain의 프레임워크 독립성을 위해 Spring HttpStatus 대신 정수로 관리한다.
 */
enum class ErrorCode(
    val code: String,
    val httpStatus: Int,
    val message: String,
) {
    // Common
    INTERNAL_ERROR("CM-001", 500, "Internal server error"),
    INVALID_INPUT("CM-002", 400, "Invalid input"),
    RESOURCE_NOT_FOUND("CM-003", 404, "Resource not found"),
    METHOD_NOT_ALLOWED("CM-004", 405, "Method not allowed"),
    ACCESS_DENIED("CM-005", 403, "Access denied"),

    // Auth
    UNAUTHORIZED("AU-001", 401, "Authentication required"),
    TOKEN_EXPIRED("AU-002", 401, "Token expired"),
    INVALID_TOKEN("AU-003", 401, "Invalid token"),
    INVALID_CREDENTIALS("AU-004", 401, "Invalid email or password"),
    DUPLICATE_EMAIL("AU-005", 409, "Email already registered"),
    DUPLICATE_NICKNAME("AU-006", 409, "Nickname already taken"),
    ACCOUNT_LOCKED("AU-007", 423, "Account temporarily locked"),
    INVALID_PROVIDER("AU-008", 400, "Invalid authentication provider"),
    SOCIAL_LOGIN_FAILED("AU-009", 401, "Social login failed"),

    // Craft
    CRAFT_NOT_FOUND("CR-001", 404, "Craft not found"),
    CRAFT_ALREADY_EXISTS("CR-002", 409, "Craft already exists"),

    // Market
    LISTING_NOT_FOUND("MK-001", 404, "Listing not found"),

    // Review
    REVIEW_NOT_FOUND("RV-001", 404, "Review not found"),
}
