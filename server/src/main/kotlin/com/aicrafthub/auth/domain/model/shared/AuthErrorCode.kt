package com.aicrafthub.auth.domain.model.shared

import com.aicrafthub.common.domain.model.ErrorCode

enum class AuthErrorCode(
    override val code: String,
    override val httpStatus: Int,
    override val message: String,
) : ErrorCode {
    UNAUTHORIZED("AU-0001", 401, "Authentication required"),
    TOKEN_EXPIRED("AU-0002", 401, "Token expired"),
    INVALID_TOKEN("AU-0003", 401, "Invalid token"),
    INVALID_CREDENTIALS("AU-0004", 401, "Invalid email or password"),
    DUPLICATE_EMAIL("AU-0005", 409, "Email already registered"),
    DUPLICATE_NICKNAME("AU-0006", 409, "Nickname already taken"),
    ACCOUNT_LOCKED("AU-0007", 423, "Account temporarily locked"),
    INVALID_PROVIDER("AU-0008", 400, "Invalid authentication provider"),
    SOCIAL_LOGIN_FAILED("AU-0009", 401, "Social login failed"),
}
