package com.aicrafthub.auth.adapter.outbound.persistence.user

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface UserJpaRepository : JpaRepository<UserJpaEntity, Long> {
    fun findByPublicId(publicId: UUID): UserJpaEntity?

    fun findByEmail(email: String): UserJpaEntity?

    fun findByProviderAndProviderId(
        provider: String,
        providerId: String,
    ): UserJpaEntity?

    fun existsByEmail(email: String): Boolean
}
