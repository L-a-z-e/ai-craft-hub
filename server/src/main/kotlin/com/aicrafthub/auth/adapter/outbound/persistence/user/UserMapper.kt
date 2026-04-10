package com.aicrafthub.auth.adapter.outbound.persistence.user

import com.aicrafthub.auth.domain.model.shared.Provider
import com.aicrafthub.auth.domain.model.user.Email
import com.aicrafthub.auth.domain.model.user.HashedPassword
import com.aicrafthub.auth.domain.model.user.Nickname
import com.aicrafthub.auth.domain.model.user.User
import com.aicrafthub.auth.domain.model.user.UserId
import com.aicrafthub.auth.domain.model.user.UserRole
import com.aicrafthub.auth.domain.model.user.UserStatus
import org.springframework.stereotype.Component
import java.time.Instant

/**
 * users + user_profiles + user_auth_state + user_roles 4개 테이블의 JPA Entity 묶음.
 */
data class UserEntitySet(
    val user: UserJpaEntity,
    val profile: UserProfileJpaEntity,
    val authState: UserAuthStateJpaEntity,
    val roleNames: Set<String> = emptySet(),
)

@Component
class UserMapper {
    fun UserEntitySet.toDomain(): User =
        User(
            id = UserId(user.publicId),
            internalId = user.id,
            email = user.email?.let { Email(it) } ?: Email.noEmail(user.provider, user.providerId),
            nickname = Nickname(profile.nickname),
            provider =
                runCatching {
                    Provider.valueOf(user.provider)
                }.getOrElse { throw IllegalStateException("잘못된 프로바이더: ${user.provider}") },
            providerId = user.providerId,
            passwordHash = user.passwordHash?.let { HashedPassword(it) },
            profileImageUrl = profile.profileImageUrl,
            domains = emptyList(),
            reputationScore = profile.reputationScore,
            onboardingCompleted = profile.onboardingCompleted,
            emailVerified = authState.emailVerified,
            roles =
                roleNames
                    .mapNotNull { name ->
                        runCatching { UserRole.valueOf(name) }.getOrNull()
                    }.toSet()
                    .ifEmpty { setOf(UserRole.USER) },
            loginFailCount = authState.loginFailCount.toInt(),
            lockedUntil = authState.lockedUntil,
            status =
                runCatching {
                    UserStatus.valueOf(user.status)
                }.getOrElse { throw IllegalStateException("잘못된 사용자 상태: ${user.status}") },
            deactivatedAt = user.deactivatedAt,
            deletionScheduledAt = user.deletionScheduledAt,
            createdAt = user.createdAt,
            updatedAt = user.updatedAt,
        )

    fun User.toJpaEntity(): UserEntitySet =
        UserEntitySet(
            user =
                UserJpaEntity(
                    id = internalId,
                    publicId = id.value,
                    email = email.value,
                    passwordHash = passwordHash?.value,
                    provider = provider.name,
                    providerId = providerId,
                    status = status.name,
                    deactivatedAt = deactivatedAt,
                    deletionScheduledAt = deletionScheduledAt,
                    createdAt = createdAt,
                    updatedAt = updatedAt,
                ),
            profile =
                UserProfileJpaEntity(
                    userId = internalId,
                    nickname = nickname.value,
                    profileImageUrl = profileImageUrl,
                    reputationScore = reputationScore,
                    onboardingCompleted = onboardingCompleted,
                    updatedAt = updatedAt,
                ),
            authState =
                UserAuthStateJpaEntity(
                    userId = internalId,
                    loginFailCount = loginFailCount.toShort(),
                    lockedUntil = lockedUntil,
                    emailVerified = emailVerified,
                    updatedAt = Instant.now(),
                ),
            roleNames = roles.map { it.name }.toSet(),
        )
}
