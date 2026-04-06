package com.aicrafthub.notification.adapter.outbound.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

/**
 * 알림 JPA 엔티티.
 */
@Entity
@Table(name = "notifications")
class NotificationJpaEntity(
    @Id
    val id: UUID,
    @Column(name = "user_id", nullable = false)
    val userId: UUID,
    @Column(nullable = false, length = 30)
    val type: String,
    @Column(nullable = false, length = 200)
    val title: String,
    @Column(nullable = false, columnDefinition = "TEXT")
    val message: String,
    @Column(name = "reference_id")
    val referenceId: UUID? = null,
    @Column(name = "reference_type", length = 30)
    val referenceType: String? = null,
    @Column(name = "is_read", nullable = false)
    val isRead: Boolean = false,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
