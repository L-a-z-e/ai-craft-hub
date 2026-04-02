package com.aicrafthub.auth.adapter.inbound.web.dto

import com.aicrafthub.auth.application.dto.AuthResult
import com.aicrafthub.auth.application.dto.PublicUserProfile
import com.aicrafthub.auth.application.dto.UserProfile

data class TokenResponse(
    val accessToken: String,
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

data class AuthUserResponse(
    val id: String,
    val email: String,
    val nickname: String,
    val provider: String,
) {
    companion object {
        fun from(result: AuthResult): AuthUserResponse =
            AuthUserResponse(
                id =
                    result.user.id.value
                        .toString(),
                email = result.user.email,
                nickname = result.user.nickname,
                provider = result.user.provider.name,
            )
    }
}

data class UserProfileResponse(
    val id: String,
    val email: String,
    val nickname: String,
    val provider: String,
    val profileImageUrl: String?,
    val domains: List<String>,
    val reputationScore: Int,
    val onboardingCompleted: Boolean,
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
                createdAt = profile.createdAt.toString(),
            )
    }
}

data class PublicUserProfileResponse(
    val id: String,
    val nickname: String,
    val profileImageUrl: String?,
    val domains: List<String>,
    val reputationScore: Int,
) {
    companion object {
        fun from(profile: PublicUserProfile): PublicUserProfileResponse =
            PublicUserProfileResponse(
                id = profile.id.value.toString(),
                nickname = profile.nickname,
                profileImageUrl = profile.profileImageUrl,
                domains = profile.domains,
                reputationScore = profile.reputationScore,
            )
    }
}
