package com.aicrafthub.auth.adapter.outbound.persistence

import com.aicrafthub.auth.domain.model.Email
import com.aicrafthub.auth.domain.model.HashedPassword
import com.aicrafthub.auth.domain.model.Nickname
import com.aicrafthub.auth.domain.model.Provider
import com.aicrafthub.auth.domain.model.User
import com.aicrafthub.auth.domain.model.UserId
import com.aicrafthub.auth.domain.model.UserRole
import com.aicrafthub.auth.domain.model.UserStatus
import com.aicrafthub.auth.domain.model.UserTier
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("UserMapper Round-trip")
class UserMapperTest {
    private val mapper = UserMapper()

    @Test
    fun `should_preserveAllFields_when_roundTrip`() {
        val publicId = UUID.randomUUID()
        val internalId = 42L
        val now = Instant.now()
        val lockUntil = now.plusSeconds(900)

        val original =
            User(
                id = UserId(publicId),
                internalId = internalId,
                email = Email.of("test@example.com"),
                nickname = Nickname("testuser"),
                provider = Provider.EMAIL,
                providerId = null,
                passwordHash = HashedPassword("hashed_pw"),
                profileImageUrl = "https://cdn.example.com/profile.jpg",
                domains = emptyList(),
                reputationScore = 150,
                onboardingCompleted = true,
                emailVerified = true,
                role = UserRole.CREATOR,
                tier = UserTier.PRO,
                loginFailCount = 2,
                lockedUntil = lockUntil,
                status = UserStatus.ACTIVE,
                deactivatedAt = null,
                deletionScheduledAt = null,
                createdAt = now,
                updatedAt = now,
            )

        // domain → EntitySet
        val entitySet = with(mapper) { original.toJpaEntity() }

        // EntitySet에서 authState의 updatedAt을 고정값으로 교체하여 round-trip 검증
        // (toJpaEntity에서 authState.updatedAt = Instant.now()로 새 값이 들어가므로 그 엔티티 그대로 toDomain)
        val result = with(mapper) { entitySet.toDomain() }

        // 기본 식별자 및 메타 필드 검증
        assertEquals(original.id, result.id)
        assertEquals(original.internalId, result.internalId)
        assertEquals(original.email, result.email)
        assertEquals(original.nickname, result.nickname)
        assertEquals(original.provider, result.provider)
        assertEquals(original.providerId, result.providerId)
        assertEquals(original.passwordHash, result.passwordHash)
        assertEquals(original.profileImageUrl, result.profileImageUrl)
        assertEquals(original.reputationScore, result.reputationScore)
        assertEquals(original.onboardingCompleted, result.onboardingCompleted)
        assertEquals(original.emailVerified, result.emailVerified)
        assertEquals(original.role, result.role)
        assertEquals(original.tier, result.tier)
        assertEquals(original.loginFailCount, result.loginFailCount)
        assertEquals(original.lockedUntil, result.lockedUntil)
        assertEquals(original.status, result.status)
        assertEquals(original.deactivatedAt, result.deactivatedAt)
        assertEquals(original.deletionScheduledAt, result.deletionScheduledAt)
        assertEquals(original.createdAt, result.createdAt)
        // updatedAt: toJpaEntity 내부에서 Instant.now() 사용하므로 검증 제외
    }

    @Test
    fun `should_preserveFields_when_socialUserRoundTrip`() {
        val publicId = UUID.randomUUID()
        val now = Instant.now()

        val original =
            User(
                id = UserId(publicId),
                internalId = 10L,
                email = Email("kakao-12345@noemail.aicrafthub.com"),
                nickname = Nickname("kakaouser"),
                provider = Provider.KAKAO,
                providerId = "kakao-12345",
                passwordHash = null,
                profileImageUrl = null,
                domains = emptyList(),
                reputationScore = 0,
                onboardingCompleted = false,
                emailVerified = false,
                role = UserRole.USER,
                tier = UserTier.FREE,
                loginFailCount = 0,
                lockedUntil = null,
                status = UserStatus.ACTIVE,
                deactivatedAt = null,
                deletionScheduledAt = null,
                createdAt = now,
                updatedAt = now,
            )

        val entitySet = with(mapper) { original.toJpaEntity() }
        val result = with(mapper) { entitySet.toDomain() }

        assertEquals(original.id, result.id)
        assertEquals(original.provider, result.provider)
        assertEquals(original.providerId, result.providerId)
        assertEquals(original.passwordHash, result.passwordHash)
        assertEquals(original.role, result.role)
        assertEquals(original.tier, result.tier)
        assertEquals(original.status, result.status)
    }
}
