package com.aicrafthub.auth.adapter.inbound.web.user.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Email
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

@Schema(description = "로그인 요청")
data class LoginRequest(
    @field:Schema(description = "이메일 주소", example = "user@example.com")
    @field:NotBlank
    @field:Email
    val email: String,
    @field:Schema(description = "비밀번호", example = "SecureP@ss1")
    @field:NotBlank
    val password: String,
)

@Schema(description = "회원가입 요청")
data class RegisterRequest(
    @field:Schema(description = "이메일 주소", example = "user@example.com", format = "email")
    @field:NotBlank
    @field:Email
    val email: String,
    @field:Schema(description = "비밀번호 (8~100자)", minLength = 8, maxLength = 100)
    @field:NotBlank
    @field:Size(min = 8, max = 100)
    val password: String,
    @field:Schema(description = "닉네임 (2~20자)", example = "craftmaster", minLength = 2, maxLength = 20)
    @field:NotBlank
    @field:Size(min = 2, max = 20)
    val nickname: String,
)

@Schema(description = "토큰 갱신 요청")
data class RefreshRequest(
    @field:Schema(description = "refresh token")
    @field:NotBlank
    val refreshToken: String,
)

@Schema(description = "비밀번호 변경 요청")
data class ChangePasswordRequest(
    @field:Schema(description = "현재 비밀번호")
    @field:NotBlank
    @field:Size(max = 100)
    val currentPassword: String,
    @field:Schema(description = "새 비밀번호 (8~100자)", minLength = 8, maxLength = 100)
    @field:NotBlank
    @field:Size(min = 8, max = 100)
    val newPassword: String,
)

@Schema(description = "프로필 수정 요청")
data class UpdateProfileRequest(
    @field:Schema(description = "닉네임 (2~20자)", example = "newname", minLength = 2, maxLength = 20)
    @field:Size(min = 2, max = 20)
    val nickname: String? = null,
    @field:Schema(description = "전문 도메인 목록", example = "[\"AI\", \"DevOps\"]")
    val domains: List<String>? = null,
    @field:Schema(description = "프로필 이미지 URL")
    val profileImageUrl: String? = null,
)
