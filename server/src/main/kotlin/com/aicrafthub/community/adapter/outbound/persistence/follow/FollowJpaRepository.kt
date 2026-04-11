package com.aicrafthub.community.adapter.outbound.persistence.follow

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository

interface FollowJpaRepository : JpaRepository<FollowJpaEntity, FollowId> {
    fun existsByFollowerIdAndFollowingId(
        followerId: Long,
        followingId: Long,
    ): Boolean

    fun deleteByFollowerIdAndFollowingId(
        followerId: Long,
        followingId: Long,
    )

    fun countByFollowerId(followerId: Long): Long

    fun countByFollowingId(followingId: Long): Long

    fun findByFollowerIdOrderByCreatedAtDesc(
        followerId: Long,
        pageable: Pageable,
    ): Page<FollowJpaEntity>

    fun findByFollowingIdOrderByCreatedAtDesc(
        followingId: Long,
        pageable: Pageable,
    ): Page<FollowJpaEntity>
}
