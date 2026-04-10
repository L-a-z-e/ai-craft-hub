package com.aicrafthub.auth.domain.model.user

import com.aicrafthub.auth.domain.model.shared.Provider
import com.aicrafthub.common.domain.model.BaseEntity
import java.time.Duration
import java.time.Instant

/**
 * 사용자 애그리거트 루트.
 * 불변 객체로 상태 변경 시 새 인스턴스를 반환한다.
 */
class User(
    id: UserId,
    val internalId: Long = 0L,
    val email: Email,
    val nickname: Nickname,
    val provider: Provider,
    val providerId: String? = null,
    val passwordHash: HashedPassword? = null,
    val profileImageUrl: String? = null,
    val domains: List<String> = emptyList(),
    val reputationScore: Int = 0,
    val onboardingCompleted: Boolean = false,
    val emailVerified: Boolean = false,
    val roles: Set<UserRole> = setOf(UserRole.USER),
    val loginFailCount: Int = 0,
    val lockedUntil: Instant? = null,
    val status: UserStatus = UserStatus.ACTIVE,
    val deactivatedAt: Instant? = null,
    val deletionScheduledAt: Instant? = null,
    createdAt: Instant = Instant.now(),
    updatedAt: Instant = Instant.now(),
) : BaseEntity<UserId>(id, createdAt, updatedAt) {
    fun isLocked(): Boolean = lockedUntil != null && Instant.now().isBefore(lockedUntil)

    fun hasRole(role: UserRole): Boolean = role in roles

    fun addRole(role: UserRole): User = copy(roles = roles + role)

    fun removeRole(role: UserRole): User = copy(roles = roles - role)

    fun incrementLoginFailCount(): User =
        copy(
            loginFailCount = loginFailCount + 1,
        )

    fun lock(until: Instant): User =
        copy(
            lockedUntil = until,
        )

    fun resetLoginFailCount(): User =
        copy(
            loginFailCount = 0,
            lockedUntil = null,
        )

    fun updateProfile(
        nickname: Nickname = this.nickname,
        domains: List<String> = this.domains,
        profileImageUrl: String? = this.profileImageUrl,
    ): User =
        copy(
            nickname = nickname,
            domains = domains,
            profileImageUrl = profileImageUrl,
        )

    fun syncSocialProfile(
        nickname: Nickname = this.nickname,
        profileImageUrl: String? = this.profileImageUrl,
    ): User =
        copy(
            nickname = nickname,
            profileImageUrl = profileImageUrl,
        )

    fun completeOnboarding(): User = copy(onboardingCompleted = true)

    /**
     * 회원 탈퇴 처리. status를 DELETED로 변경하고 삭제 예정 일시를 설정한다.
     */
    fun withdraw(gracePeriodDays: Long = WITHDRAWAL_GRACE_PERIOD_DAYS): User {
        val now = Instant.now()
        return copy(
            status = UserStatus.DELETED,
            deactivatedAt = now,
            deletionScheduledAt = now.plus(Duration.ofDays(gracePeriodDays)),
        )
    }

    /**
     * 비밀번호를 변경한다.
     */
    fun changePassword(newHash: HashedPassword): User = copy(passwordHash = newHash)

    private fun copy(
        email: Email = this.email,
        nickname: Nickname = this.nickname,
        provider: Provider = this.provider,
        providerId: String? = this.providerId,
        passwordHash: HashedPassword? = this.passwordHash,
        profileImageUrl: String? = this.profileImageUrl,
        domains: List<String> = this.domains,
        reputationScore: Int = this.reputationScore,
        onboardingCompleted: Boolean = this.onboardingCompleted,
        emailVerified: Boolean = this.emailVerified,
        roles: Set<UserRole> = this.roles,
        loginFailCount: Int = this.loginFailCount,
        lockedUntil: Instant? = this.lockedUntil,
        status: UserStatus = this.status,
        deactivatedAt: Instant? = this.deactivatedAt,
        deletionScheduledAt: Instant? = this.deletionScheduledAt,
    ): User =
        User(
            id = id,
            internalId = internalId,
            email = email,
            nickname = nickname,
            provider = provider,
            providerId = providerId,
            passwordHash = passwordHash,
            profileImageUrl = profileImageUrl,
            domains = domains,
            reputationScore = reputationScore,
            onboardingCompleted = onboardingCompleted,
            emailVerified = emailVerified,
            roles = roles,
            loginFailCount = loginFailCount,
            lockedUntil = lockedUntil,
            status = status,
            deactivatedAt = deactivatedAt,
            deletionScheduledAt = deletionScheduledAt,
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )

    companion object {
        const val MAX_LOGIN_ATTEMPTS = 5
        val LOCK_DURATION: Duration = Duration.ofMinutes(15)
        const val WITHDRAWAL_GRACE_PERIOD_DAYS = 30L

        fun createEmailUser(
            email: Email,
            nickname: Nickname,
            passwordHash: HashedPassword,
        ): User =
            User(
                id = UserId.generate(),
                email = email,
                nickname = nickname,
                provider = Provider.EMAIL,
                passwordHash = passwordHash,
                roles = setOf(UserRole.USER),
            )

        fun createSocialUser(
            email: Email,
            nickname: Nickname,
            provider: Provider,
            providerId: String,
            profileImageUrl: String? = null,
        ): User {
            require(provider != Provider.EMAIL) {
                "소셜 사용자 생성에 EMAIL 프로바이더를 사용할 수 없습니다"
            }
            return User(
                id = UserId.generate(),
                email = email,
                nickname = nickname,
                provider = provider,
                providerId = providerId,
                profileImageUrl = profileImageUrl,
                roles = setOf(UserRole.USER),
            )
        }
    }
}
