package com.aicrafthub.review.adapter.outbound.persistence.report

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "skill_reports")
class SkillReportJpaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,
    @Column(name = "public_id", nullable = false, unique = true)
    val publicId: UUID = UUID.randomUUID(),
    @Column(name = "reporter_id", nullable = false)
    val reporterId: Long,
    @Column(name = "skill_id", nullable = false)
    val skillId: Long,
    @Column(nullable = false, length = 30)
    val reason: String,
    @Column(columnDefinition = "TEXT")
    val description: String? = null,
    @Column(nullable = false, length = 20)
    val status: String = "PENDING",
    @Column(name = "reason_detail", length = 1000)
    val reasonDetail: String? = null,
    @Column(name = "resolved_by")
    val resolvedBy: Long? = null,
    @Column(length = 1000)
    val resolution: String? = null,
    @Column(name = "resolved_at")
    val resolvedAt: Instant? = null,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
