package com.aicrafthub.notification.domain.model.shared

import com.aicrafthub.common.domain.model.ErrorCode

enum class NotificationErrorCode(
    override val code: String,
    override val httpStatus: Int,
    override val message: String,
) : ErrorCode {
    NOTIFICATION_NOT_FOUND("NF-0001", 404, "Notification not found"),
    NOTIFICATION_ACCESS_DENIED("NF-0002", 403, "No permission to access this notification"),
    EMAIL_ALREADY_VERIFIED("NF-0003", 409, "Email already verified"),
    EMAIL_VERIFY_TOKEN_EXPIRED("NF-0004", 410, "Email verification token expired"),
    EMAIL_VERIFY_TOKEN_INVALID("NF-0005", 400, "Invalid email verification token"),
    EMAIL_SEND_FAILED("NF-0006", 500, "Failed to send email"),
    SSE_CONNECTION_FAILED("NF-0007", 500, "SSE connection failed"),
    DEVICE_TOKEN_NOT_FOUND("NF-0008", 404, "Device token not found"),
}
