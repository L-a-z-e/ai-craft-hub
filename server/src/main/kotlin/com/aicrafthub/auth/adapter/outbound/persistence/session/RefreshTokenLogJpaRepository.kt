package com.aicrafthub.auth.adapter.outbound.persistence.session

import org.springframework.data.jpa.repository.JpaRepository

interface RefreshTokenLogJpaRepository : JpaRepository<RefreshTokenLogJpaEntity, Long> {
    fun existsByTokenJtiAndAction(
        tokenJti: String,
        action: String,
    ): Boolean
}
