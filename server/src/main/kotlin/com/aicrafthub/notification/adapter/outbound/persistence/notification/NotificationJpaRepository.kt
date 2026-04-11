package com.aicrafthub.notification.adapter.outbound.persistence.notification

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import org.springframework.data.jpa.repository.Modifying
import org.springframework.data.jpa.repository.Query
import org.springframework.data.repository.query.Param
import java.time.Instant
import java.util.UUID

/**
 * 알림 JPA 리포지토리.
 */
interface NotificationJpaRepository : JpaRepository<NotificationJpaEntity, Long> {
    fun findByPublicId(publicId: UUID): NotificationJpaEntity?

    fun findByUserId(
        userId: Long,
        pageable: Pageable,
    ): Page<NotificationJpaEntity>

    /** read_at IS NULL = 미읽음 */
    fun countByUserIdAndReadAtIsNull(userId: Long): Long

    @Modifying
    @Query("UPDATE NotificationJpaEntity n SET n.readAt = :now WHERE n.userId = :userId AND n.readAt IS NULL")
    fun markAllAsRead(
        @Param("userId") userId: Long,
        @Param("now") now: Instant,
    )
}
