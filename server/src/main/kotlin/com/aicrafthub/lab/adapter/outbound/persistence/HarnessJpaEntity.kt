package com.aicrafthub.lab.adapter.outbound.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "harnesses")
class HarnessJpaEntity(
    @Id
    val id: UUID,
    @Column(name = "creator_id", nullable = false)
    val creatorId: UUID,
    @Column(nullable = false, length = 100)
    val name: String,
    @Column(columnDefinition = "TEXT")
    val description: String? = null,
    @Column(name = "is_public", nullable = false)
    val isPublic: Boolean = false,
    @Column(nullable = false, length = 20)
    val status: String = "DRAFT",
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
