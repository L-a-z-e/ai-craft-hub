package com.aicrafthub.common.domain.model

/**
 * 중앙화된 에러 코드. packages/shared의 ErrorPrefix 규칙을 따른다.
 *
 * 형식: {모듈_접두사}-{4자리 번호}
 * - CM: Common, AU: Auth, CR: Craft, MK: Market, RV: Review, PM: Payment, NF: Notification, AI: AI, CO: Community, LA: Lab
 *
 * 번호 대역:
 * - 0001~0999: 일반 에러
 * - 1000~1999: 검증/입력 에러
 * - 2000~2999: 상태/권한 에러
 * - 3000~: 확장 예약
 *
 * [httpStatus]는 domain의 프레임워크 독립성을 위해 Spring HttpStatus 대신 정수로 관리한다.
 */
enum class ErrorCode(
    val code: String,
    val httpStatus: Int,
    val message: String,
) {
    // Common
    INTERNAL_ERROR("CM-0001", 500, "Internal server error"),
    INVALID_INPUT("CM-0002", 400, "Invalid input"),
    RESOURCE_NOT_FOUND("CM-0003", 404, "Resource not found"),
    METHOD_NOT_ALLOWED("CM-0004", 405, "Method not allowed"),
    ACCESS_DENIED("CM-0005", 403, "Access denied"),
    RATE_LIMIT_EXCEEDED("CM-0006", 429, "Too many requests"),

    // Auth
    UNAUTHORIZED("AU-0001", 401, "Authentication required"),
    TOKEN_EXPIRED("AU-0002", 401, "Token expired"),
    INVALID_TOKEN("AU-0003", 401, "Invalid token"),
    INVALID_CREDENTIALS("AU-0004", 401, "Invalid email or password"),
    DUPLICATE_EMAIL("AU-0005", 409, "Email already registered"),
    DUPLICATE_NICKNAME("AU-0006", 409, "Nickname already taken"),
    ACCOUNT_LOCKED("AU-0007", 423, "Account temporarily locked"),
    INVALID_PROVIDER("AU-0008", 400, "Invalid authentication provider"),
    SOCIAL_LOGIN_FAILED("AU-0009", 401, "Social login failed"),

    // Craft
    CRAFT_NOT_FOUND("CR-0001", 404, "Craft not found"),
    CRAFT_ALREADY_EXISTS("CR-0002", 409, "Craft already exists"),
    INVALID_SKILL_STATE("CR-0003", 409, "Invalid skill state transition"),
    VERSION_CONFLICT("CR-0004", 409, "Version conflict"),
    INVALID_COMPONENT("CR-0005", 400, "Invalid skill component"),
    SKILL_MD_PARSE_ERROR("CR-0006", 400, "Failed to parse SKILL.md"),
    FILE_UPLOAD_ERROR("CR-0007", 500, "File upload failed"),
    FILE_SIZE_EXCEEDED("CR-0008", 400, "File size exceeded"),
    FILE_TYPE_NOT_ALLOWED("CR-0009", 400, "File type not allowed"),
    PUBLISH_REQUIREMENT_NOT_MET("CR-0010", 422, "Publish requirements not met"),
    SKILL_ALREADY_PUBLISHED("CR-0011", 409, "Skill is already published"),
    SKILL_PERMISSION_DENIED("CR-0012", 403, "No permission to modify this skill"),

    // Market
    LISTING_NOT_FOUND("MK-0001", 404, "Listing not found"),
    INVALID_SEARCH_CRITERIA("MK-0002", 400, "Invalid search criteria"),
    SKILL_NOT_PUBLISHED("MK-0003", 404, "Skill is not published"),

    // Review
    REVIEW_NOT_FOUND("RV-0001", 404, "Review not found"),
    DUPLICATE_REVIEW("RV-0002", 409, "Already reviewed this skill"),
    SELF_REVIEW_NOT_ALLOWED("RV-0003", 403, "Cannot review your own skill"),
    REVIEW_PERMISSION_DENIED("RV-0004", 403, "No permission to modify this review"),
    INVALID_RATING("RV-0005", 400, "Rating must be between 1 and 5"),

    // Report
    REPORT_NOT_FOUND("RP-0001", 404, "Report not found"),
    INVALID_REPORT_REASON("RP-0002", 400, "Invalid report reason"),

    // Payment
    TRANSACTION_NOT_FOUND("PM-0001", 404, "Transaction not found"),
    PAYMENT_ALREADY_CONFIRMED("PM-0002", 409, "Payment already confirmed"),
    PAYMENT_CONFIRMATION_FAILED("PM-0003", 502, "Payment confirmation failed"),
    REFUND_NOT_ALLOWED("PM-0004", 422, "Refund not allowed"),
    ALREADY_PURCHASED("PM-0005", 409, "Already purchased this skill"),
    SELF_PURCHASE_NOT_ALLOWED("PM-0006", 403, "Cannot purchase your own skill"),
    SKILL_NOT_PURCHASABLE("PM-0007", 422, "Skill is not purchasable"),
    PRICE_MISMATCH("PM-0008", 400, "Price mismatch"),

    // Notification
    NOTIFICATION_NOT_FOUND("NF-0001", 404, "Notification not found"),
    NOTIFICATION_ACCESS_DENIED("NF-0002", 403, "No permission to access this notification"),
    EMAIL_ALREADY_VERIFIED("NF-0003", 409, "Email already verified"),
    EMAIL_VERIFY_TOKEN_EXPIRED("NF-0004", 410, "Email verification token expired"),
    EMAIL_VERIFY_TOKEN_INVALID("NF-0005", 400, "Invalid email verification token"),
    EMAIL_SEND_FAILED("NF-0006", 500, "Failed to send email"),
    SSE_CONNECTION_FAILED("NF-0007", 500, "SSE connection failed"),
    DEVICE_TOKEN_NOT_FOUND("NF-0008", 404, "Device token not found"),

    // AI
    AI_SERVICE_UNAVAILABLE("AI-0001", 503, "AI service is temporarily unavailable"),
    AI_ANALYSIS_FAILED("AI-0002", 500, "AI quality analysis failed"),
    AI_EMBEDDING_FAILED("AI-0003", 500, "Embedding generation failed"),

    // Subscription
    SUBSCRIPTION_NOT_FOUND("SB-0001", 404, "Subscription not found"),
    SUBSCRIPTION_ALREADY_ACTIVE("SB-0002", 409, "Active subscription already exists"),
    BILLING_KEY_ISSUANCE_FAILED("SB-0003", 502, "Billing key issuance failed"),
    BILLING_CHARGE_FAILED("SB-0004", 502, "Billing charge failed"),
    SUBSCRIPTION_ALREADY_CANCELLED("SB-0005", 409, "Subscription already cancelled"),
    PRO_SUBSCRIPTION_REQUIRED("SB-0006", 403, "Pro subscription required"),

    // Community
    ALREADY_FOLLOWING("CO-0001", 409, "Already following this user"),
    NOT_FOLLOWING("CO-0002", 404, "Not following this user"),
    SELF_FOLLOW_NOT_ALLOWED("CO-0003", 403, "Cannot follow yourself"),
    DISCUSSION_NOT_FOUND("CO-0004", 404, "Discussion not found"),
    DISCUSSION_PERMISSION_DENIED("CO-0005", 403, "No permission to modify this discussion"),
    ANSWER_ALREADY_ACCEPTED("CO-0006", 409, "Answer already accepted"),
    ONLY_SKILL_AUTHOR_CAN_ACCEPT("CO-0007", 403, "Only skill author can accept answers"),
    USER_NOT_FOUND("CO-0008", 404, "User not found"),

    // Lab
    HARNESS_NOT_FOUND("LA-0001", 404, "Harness not found"),
    HARNESS_PERMISSION_DENIED("LA-0002", 403, "No permission to modify this harness"),
    INVALID_HARNESS_STATE("LA-0003", 409, "Invalid harness state transition"),
    EXPERIMENT_NOT_FOUND("LA-0004", 404, "Experiment not found"),
    EXPERIMENT_PERMISSION_DENIED("LA-0005", 403, "No permission to modify this experiment"),
    INVALID_EXPERIMENT_STATE("LA-0006", 409, "Invalid experiment state transition"),
    EXPERIMENT_VARIANT_LIMIT("LA-0007", 400, "Experiment must have exactly 2 variants"),
    COMPOSITION_ANALYSIS_FAILED("LA-0008", 500, "Composition analysis failed"),
    WATERMARK_FAILED("LA-0009", 500, "Watermark insertion failed"),
    WATERMARK_BUYER_NOT_FOUND("LA-0010", 404, "Watermark buyer could not be identified"),
    HARNESS_SKILL_LIMIT("LA-0011", 400, "Harness cannot exceed 10 skills"),
    DUPLICATE_HARNESS_SKILL("LA-0012", 409, "Skill already in harness"),
}
