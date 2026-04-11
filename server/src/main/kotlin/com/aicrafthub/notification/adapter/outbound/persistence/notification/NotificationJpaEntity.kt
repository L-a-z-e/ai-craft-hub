package com.aicrafthub.notification.adapter.outbound.persistence.notification

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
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
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,
    @Column(name = "public_id", nullable = false, unique = true)
    val publicId: UUID = UUID.randomUUID(),
    @Column(name = "user_id", nullable = false)
    val userId: Long,
    @Column(nullable = false, length = 30)
    val type: String,
    @Column(nullable = false, length = 200)
    val title: String,
    @Column(nullable = false, length = 1000)
    val message: String,
    @Column(name = "reference_id", length = 100)
    val referenceId: String? = null,
    @Column(name = "reference_type", length = 30)
    val referenceType: String? = null,
    @Column(name = "action_url", length = 500)
    val actionUrl: String? = null,
    @Column(name = "read_at")
    val readAt: Instant? = null,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
