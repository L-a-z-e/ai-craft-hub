package com.aicrafthub.auth.adapter.inbound.web.dto

import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

data class LoginRequest(
    @field:NotBlank
    @field:Email
    val email: String,
    @field:NotBlank
    val password: String,
)

data class RegisterRequest(
    @field:NotBlank
    @field:Email
    val email: String,
    @field:NotBlank
    @field:Size(min = 8, max = 100)
    val password: String,
    @field:NotBlank
    @field:Size(min = 2, max = 20)
    val nickname: String,
)

data class RefreshRequest(
    @field:NotBlank
    val refreshToken: String,
)

data class UpdateProfileRequest(
    @field:Size(min = 2, max = 20)
    val nickname: String? = null,
    val domains: List<String>? = null,
    val profileImageUrl: String? = null,
)
