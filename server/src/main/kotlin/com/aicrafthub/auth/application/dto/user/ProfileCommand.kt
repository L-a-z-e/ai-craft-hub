package com.aicrafthub.auth.application.dto.user

import com.aicrafthub.auth.domain.model.shared.Provider
import com.aicrafthub.auth.domain.model.user.UserId
import com.aicrafthub.auth.domain.model.user.UserRole
import com.aicrafthub.auth.domain.model.user.UserTier
import java.time.Instant

data class UpdateProfileCommand(
    val userId: UserId,
    val nickname: String? = null,
    val domains: List<String>? = null,
    val profileImageUrl: String? = null,
)

data class UserProfile(
    val id: UserId,
    val email: String,
    val nickname: String,
    val provider: Provider,
    val profileImageUrl: String?,
    val domains: List<String>,
    val reputationScore: Int,
    val onboardingCompleted: Boolean,
    val emailVerified: Boolean,
    val roles: Set<UserRole>,
    val tier: UserTier,
    val createdAt: Instant,
)

data class PublicUserProfile(
    val id: UserId,
    val nickname: String,
    val profileImageUrl: String?,
    val domains: List<String>,
    val reputationScore: Int,
    val roles: Set<UserRole>,
    val tier: UserTier,
)
