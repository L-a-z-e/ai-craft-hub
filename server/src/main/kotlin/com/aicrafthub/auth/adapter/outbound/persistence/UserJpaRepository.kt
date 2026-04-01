package com.aicrafthub.auth.adapter.outbound.persistence

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface UserJpaRepository : JpaRepository<UserJpaEntity, UUID> {
    fun findByEmail(email: String): UserJpaEntity?

    fun findByProviderAndProviderId(
        provider: String,
        providerId: String,
    ): UserJpaEntity?

    fun existsByEmail(email: String): Boolean

    fun existsByNickname(nickname: String): Boolean
}
