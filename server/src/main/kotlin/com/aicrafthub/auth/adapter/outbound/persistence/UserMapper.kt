package com.aicrafthub.auth.adapter.outbound.persistence

import com.aicrafthub.auth.domain.model.Email
import com.aicrafthub.auth.domain.model.HashedPassword
import com.aicrafthub.auth.domain.model.Nickname
import com.aicrafthub.auth.domain.model.Provider
import com.aicrafthub.auth.domain.model.User
import com.aicrafthub.auth.domain.model.UserId

fun UserJpaEntity.toDomain(): User =
    User(
        id = UserId(id),
        email = Email(email ?: "no-email-${provider}_$providerId@noemail.aicrafthub.com"),
        nickname = Nickname(nickname),
        provider = Provider.valueOf(provider),
        providerId = providerId,
        passwordHash = passwordHash?.let { HashedPassword(it) },
        profileImageUrl = profileImageUrl,
        domains = domains,
        reputationScore = reputationScore,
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
        loginFailCount = loginFailCount,
        lockedUntil = lockedUntil,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
