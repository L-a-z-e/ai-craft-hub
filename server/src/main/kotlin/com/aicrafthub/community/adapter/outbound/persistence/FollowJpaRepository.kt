package com.aicrafthub.community.adapter.outbound.persistence

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface FollowJpaRepository : JpaRepository<FollowJpaEntity, UUID> {
    fun existsByFollowerIdAndFollowingId(
        followerId: UUID,
        followingId: UUID,
    ): Boolean

    fun deleteByFollowerIdAndFollowingId(
        followerId: UUID,
        followingId: UUID,
    )

    fun countByFollowerId(followerId: UUID): Long

    fun countByFollowingId(followingId: UUID): Long

    fun findByFollowerIdOrderByCreatedAtDesc(
        followerId: UUID,
        pageable: Pageable,
    ): Page<FollowJpaEntity>

    fun findByFollowingIdOrderByCreatedAtDesc(
        followingId: UUID,
        pageable: Pageable,
    ): Page<FollowJpaEntity>
}
