package com.aicrafthub.auth.adapter.outbound.persistence.user

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "user_profiles")
class UserProfileJpaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,
    @Column(name = "user_id", nullable = false, unique = true)
    val userId: Long,
    @Column(name = "public_id", nullable = false, unique = true)
    val publicId: UUID = UUID.randomUUID(),
    @Column(nullable = false, unique = true, length = 30)
    val nickname: String,
    @Column(name = "profile_image_url", length = 500)
    val profileImageUrl: String? = null,
    @Column(length = 1000)
    val bio: String? = null,
    @Column(name = "reputation_score", nullable = false)
    val reputationScore: Int = 0,
    @Column(name = "onboarding_completed", nullable = false)
    val onboardingCompleted: Boolean = false,
    @Column(name = "follower_count", nullable = false)
    val followerCount: Int = 0,
    @Column(name = "following_count", nullable = false)
    val followingCount: Int = 0,
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
