package com.aicrafthub.auth.adapter.outbound.persistence

import org.springframework.data.jpa.repository.JpaRepository

interface UserProfileJpaRepository : JpaRepository<UserProfileJpaEntity, Long> {
    fun findByUserId(userId: Long): UserProfileJpaEntity?

    fun existsByNickname(nickname: String): Boolean
}
