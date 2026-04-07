package com.aicrafthub.community.adapter.outbound.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "follows")
class FollowJpaEntity(
    @Id
    val id: UUID,
    @Column(name = "follower_id", nullable = false)
    val followerId: UUID,
    @Column(name = "following_id", nullable = false)
    val followingId: UUID,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
)
