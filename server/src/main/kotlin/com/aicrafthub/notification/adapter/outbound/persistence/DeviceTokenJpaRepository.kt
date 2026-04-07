package com.aicrafthub.notification.adapter.outbound.persistence

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

/**
 * 디바이스 토큰 JPA 리포지토리.
 */
interface DeviceTokenJpaRepository : JpaRepository<DeviceTokenJpaEntity, UUID> {
    fun findByUserId(userId: UUID): List<DeviceTokenJpaEntity>

    fun findByToken(token: String): DeviceTokenJpaEntity?

    fun deleteByToken(token: String)

    fun deleteByUserIdAndToken(
        userId: UUID,
        token: String,
    )
}
