package com.aicrafthub.auth.adapter.outbound.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "users")
class UserJpaEntity(
    @Id
    val id: UUID,
    @Column(unique = true)
    val email: String?,
    @Column(name = "password_hash")
    val passwordHash: String?,
    @Column(unique = true, nullable = false, length = 50)
    val nickname: String,
    @Column(nullable = false, length = 20)
    val provider: String,
    @Column(name = "provider_id")
    val providerId: String?,
    @Column(name = "profile_image_url", length = 500)
    val profileImageUrl: String?,
    @JdbcTypeCode(SqlTypes.ARRAY)
    @Column(columnDefinition = "TEXT[]")
    val domains: List<String> = emptyList(),
    @Column(name = "reputation_score", nullable = false)
    val reputationScore: Int = 0,
    @Column(name = "onboarding_completed", nullable = false)
    val onboardingCompleted: Boolean = false,
    @Column(name = "email_verified", nullable = false)
    val emailVerified: Boolean = false,
    @Column(nullable = false, length = 10)
    val role: String = "USER",
    @Column(nullable = false, length = 10)
    val tier: String = "FREE",
    @Column(name = "login_fail_count", nullable = false)
    val loginFailCount: Int = 0,
    @Column(name = "locked_until")
    val lockedUntil: Instant? = null,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
