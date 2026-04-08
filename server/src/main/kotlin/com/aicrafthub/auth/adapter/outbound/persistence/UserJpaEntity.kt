package com.aicrafthub.auth.adapter.outbound.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "users")
class UserJpaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,
    @Column(name = "public_id", nullable = false, unique = true)
    val publicId: UUID = UUID.randomUUID(),
    @Column(unique = true)
    val email: String?,
    @Column(name = "password_hash")
    val passwordHash: String?,
    @Column(nullable = false, length = 20)
    val provider: String,
    @Column(name = "provider_id")
    val providerId: String?,
    @Column(nullable = false, length = 10)
    val role: String = "USER",
    @Column(nullable = false, length = 10)
    val tier: String = "FREE",
    @Column(nullable = false, length = 15)
    val status: String = "ACTIVE",
    @Column(name = "deactivated_at")
    val deactivatedAt: Instant? = null,
    @Column(name = "deletion_scheduled_at")
    val deletionScheduledAt: Instant? = null,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
