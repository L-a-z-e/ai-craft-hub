package com.aicrafthub.auth.adapter.inbound.web.user.dto

import com.aicrafthub.auth.application.dto.shared.AuthResult
import com.aicrafthub.auth.application.dto.user.PublicUserProfile
import com.aicrafthub.auth.application.dto.user.UserProfile
import com.fasterxml.jackson.annotation.JsonInclude
import io.swagger.v3.oas.annotations.media.Schema

@Schema(description = "토큰 응답")
data class TokenResponse(
    @Schema(description = "액세스 토큰", example = "eyJhbGciOiJSUzI1NiJ9...")
    val accessToken: String,
    @Schema(description = "리프레시 토큰", example = "eyJhbGciOiJSUzI1NiJ9...")
    val refreshToken: String,
) {
    companion object {
        fun from(result: AuthResult): TokenResponse =
            TokenResponse(
                accessToken = result.accessToken,
                refreshToken = result.refreshToken,
            )
    }
}

@Schema(description = "인증 사용자 정보")
@JsonInclude(JsonInclude.Include.NON_NULL)
data class AuthUserResponse(
    @Schema(description = "사용자 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    val id: String,
    @Schema(description = "이메일", example = "user@example.com")
    val email: String,
    @Schema(description = "닉네임", example = "CraftMaster")
    val nickname: String,
    @Schema(description = "인증 프로바이더", example = "EMAIL")
    val provider: String,
    @Schema(description = "액세스 토큰 (모바일 클라이언트용, X-Client-Type: mobile 헤더 필요)", example = "eyJhbGciOiJSUzI1NiJ9...")
    val accessToken: String? = null,
    @Schema(description = "리프레시 토큰 (모바일 클라이언트용, X-Client-Type: mobile 헤더 필요)", example = "eyJhbGciOiJSUzI1NiJ9...")
    val refreshToken: String? = null,
) {
    companion object {
        /**
         * AuthResult를 AuthUserResponse로 변환한다.
         * @param includeTokens true이면 body에 토큰을 포함한다 (모바일 클라이언트용).
         *                      false이면 토큰을 null로 설정하여 body에서 제외한다 (웹은 httpOnly 쿠키 사용).
         */
        fun from(
            result: AuthResult,
            includeTokens: Boolean = false,
        ): AuthUserResponse =
            AuthUserResponse(
                id =
                    result.user.id.value
                        .toString(),
                email = result.user.email,
                nickname = result.user.nickname,
                provider = result.user.provider.name,
                accessToken = if (includeTokens) result.accessToken else null,
                refreshToken = if (includeTokens) result.refreshToken else null,
            )
    }
}

@Schema(description = "사용자 프로필 (상세)")
data class UserProfileResponse(
    @Schema(description = "사용자 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    val id: String,
    @Schema(description = "이메일", example = "user@example.com")
    val email: String,
    @Schema(description = "닉네임", example = "CraftMaster")
    val nickname: String,
    @Schema(description = "인증 프로바이더", example = "EMAIL")
    val provider: String,
    @Schema(description = "프로필 이미지 URL", example = "https://cdn.example.com/avatar.png")
    val profileImageUrl: String?,
    @Schema(description = "전문 도메인 목록", example = "[\"AI\", \"Prompt Engineering\"]")
    val domains: List<String>,
    @Schema(description = "평판 점수", example = "85")
    val reputationScore: Int,
    @Schema(description = "온보딩 완료 여부", example = "true")
    val onboardingCompleted: Boolean,
    @Schema(description = "이메일 인증 여부", example = "false")
    val emailVerified: Boolean,
    @Schema(description = "사용자 역할 목록", example = "[\"USER\", \"CREATOR\"]")
    val roles: List<String>,
    @Schema(description = "구독 티어", example = "FREE")
    val tier: String,
    @Schema(description = "가입일시", example = "2026-01-15T09:30:00Z")
    val createdAt: String,
) {
    companion object {
        fun from(profile: UserProfile): UserProfileResponse =
            UserProfileResponse(
                id = profile.id.value.toString(),
                email = profile.email,
                nickname = profile.nickname,
                provider = profile.provider.name,
                profileImageUrl = profile.profileImageUrl,
                domains = profile.domains,
                reputationScore = profile.reputationScore,
                onboardingCompleted = profile.onboardingCompleted,
                emailVerified = profile.emailVerified,
                roles = profile.roles.map { it.name },
                tier = profile.tier.name,
                createdAt = profile.createdAt.toString(),
            )
    }
}

@Schema(description = "공개 사용자 프로필")
data class PublicUserProfileResponse(
    @Schema(description = "사용자 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    val id: String,
    @Schema(description = "닉네임", example = "CraftMaster")
    val nickname: String,
    @Schema(description = "프로필 이미지 URL", example = "https://cdn.example.com/avatar.png")
    val profileImageUrl: String?,
    @Schema(description = "전문 도메인 목록", example = "[\"AI\", \"NLP\"]")
    val domains: List<String>,
    @Schema(description = "평판 점수", example = "85")
    val reputationScore: Int,
    @Schema(description = "사용자 역할 목록", example = "[\"USER\"]")
    val roles: List<String>,
    @Schema(description = "구독 티어", example = "FREE")
    val tier: String,
) {
    companion object {
        fun from(profile: PublicUserProfile): PublicUserProfileResponse =
            PublicUserProfileResponse(
                id = profile.id.value.toString(),
                nickname = profile.nickname,
                profileImageUrl = profile.profileImageUrl,
                domains = profile.domains,
                reputationScore = profile.reputationScore,
                roles = profile.roles.map { it.name },
                tier = profile.tier.name,
            )
    }
}
