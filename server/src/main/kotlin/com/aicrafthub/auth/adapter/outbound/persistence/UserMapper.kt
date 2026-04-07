package com.aicrafthub.auth.adapter.outbound.persistence

import com.aicrafthub.auth.domain.model.Email
import com.aicrafthub.auth.domain.model.HashedPassword
import com.aicrafthub.auth.domain.model.Nickname
import com.aicrafthub.auth.domain.model.Provider
import com.aicrafthub.auth.domain.model.User
import com.aicrafthub.auth.domain.model.UserId
import com.aicrafthub.auth.domain.model.UserRole
import com.aicrafthub.auth.domain.model.UserTier

fun UserJpaEntity.toDomain(): User =
    User(
        id = UserId(id),
        email = email?.let { Email(it) } ?: Email.noEmail(provider, providerId),
        nickname = Nickname(nickname),
        provider =
            runCatching {
                Provider.valueOf(
                    provider,
                )
            }.getOrElse { throw IllegalStateException("잘못된 프로바이더: $provider") },
        providerId = providerId,
        passwordHash = passwordHash?.let { HashedPassword(it) },
        profileImageUrl = profileImageUrl,
        domains = domains,
        reputationScore = reputationScore,
        onboardingCompleted = onboardingCompleted,
        emailVerified = emailVerified,
        role =
            runCatching {
                UserRole.valueOf(role)
            }.getOrDefault(UserRole.USER),
        tier =
            runCatching {
                UserTier.valueOf(tier)
            }.getOrDefault(UserTier.FREE),
        loginFailCount = loginFailCount,
        lockedUntil = lockedUntil,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

fun User.toJpaEntity(): UserJpaEntity =
    UserJpaEntity(
        id = id.value,
        email = email.value,
        passwordHash = passwordHash?.value,
        nickname = nickname.value,
        provider = provider.name,
        providerId = providerId,
        profileImageUrl = profileImageUrl,
        domains = domains,
        reputationScore = reputationScore,
        onboardingCompleted = onboardingCompleted,
        emailVerified = emailVerified,
        role = role.name,
        tier = tier.name,
        loginFailCount = loginFailCount,
        lockedUntil = lockedUntil,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
