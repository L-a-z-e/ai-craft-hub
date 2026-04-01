package com.aicrafthub.auth.adapter.outbound.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "refresh_token_logs")
class RefreshTokenLogJpaEntity(
    @Id
    val id: UUID = UUID.randomUUID(),
    @Column(name = "user_id", nullable = false)
    val userId: UUID,
    @Column(name = "token_jti", nullable = false)
    val tokenJti: String,
    @Column(name = "family_id", nullable = false)
    val familyId: String,
    @Column(nullable = false, length = 20)
    val action: String,
    @Column(name = "ip_address", length = 45)
    val ipAddress: String? = null,
    @Column(name = "user_agent")
    val userAgent: String? = null,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
)
