package com.aicrafthub.auth.application.dto

import com.aicrafthub.auth.domain.model.Provider

data class RegisterCommand(
    val email: String,
    val password: String,
    val nickname: String,
)

data class LoginCommand(
    val email: String,
    val password: String,
)

data class SocialLoginCommand(
    val provider: Provider,
    val providerId: String,
    val email: String?,
    val nickname: String,
    val profileImageUrl: String? = null,
)

data class RefreshCommand(
    val refreshToken: String,
)

data class LogoutCommand(
    val accessToken: String,
    val refreshToken: String,
)
