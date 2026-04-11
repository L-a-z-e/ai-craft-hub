package com.aicrafthub.notification.adapter.outbound.persistence.devicetoken

import org.springframework.data.jpa.repository.JpaRepository

/**
 * 디바이스 토큰 JPA 리포지토리.
 */
interface DeviceTokenJpaRepository : JpaRepository<DeviceTokenJpaEntity, Long> {
    fun findByUserId(userId: Long): List<DeviceTokenJpaEntity>

    fun findByToken(token: String): DeviceTokenJpaEntity?

    fun deleteByToken(token: String)

    fun deleteByUserIdAndToken(
        userId: Long,
        token: String,
    )
}
