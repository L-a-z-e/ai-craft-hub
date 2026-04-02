package com.aicrafthub.review.adapter.outbound.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "skill_reports")
class SkillReportJpaEntity(
    @Id
    val id: UUID,
    @Column(name = "reporter_id", nullable = false)
    val reporterId: UUID,
    @Column(name = "skill_id", nullable = false)
    val skillId: UUID,
    @Column(nullable = false, length = 30)
    val reason: String,
    @Column(columnDefinition = "TEXT")
    val description: String? = null,
    @Column(nullable = false, length = 20)
    val status: String = "PENDING",
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
