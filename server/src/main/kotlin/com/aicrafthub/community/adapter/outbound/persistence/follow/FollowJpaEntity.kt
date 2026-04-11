package com.aicrafthub.community.adapter.outbound.persistence.follow

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.IdClass
import jakarta.persistence.Table
import java.io.Serializable
import java.time.Instant

/** follows 테이블 복합 PK 클래스 */
data class FollowId(
    val followerId: Long = 0L,
    val followingId: Long = 0L,
) : Serializable

@Entity
@Table(name = "follows")
@IdClass(FollowId::class)
class FollowJpaEntity(
    @Id
    @Column(name = "follower_id", nullable = false)
    val followerId: Long,
    @Id
    @Column(name = "following_id", nullable = false)
    val followingId: Long,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
)
