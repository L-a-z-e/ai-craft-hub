package com.aicrafthub.auth.adapter.outbound.persistence

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface RefreshTokenLogJpaRepository : JpaRepository<RefreshTokenLogJpaEntity, UUID> {
    fun existsByTokenJtiAndAction(
        tokenJti: String,
        action: String,
    ): Boolean
}
