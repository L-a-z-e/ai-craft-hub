package com.aicrafthub.review.adapter.outbound.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "skill_reviews")
class SkillReviewJpaEntity(
    @Id
    val id: UUID,
    @Column(name = "skill_id", nullable = false)
    val skillId: UUID,
    @Column(name = "reviewer_id", nullable = false)
    val reviewerId: UUID,
    @Column(nullable = false)
    val rating: Short,
    @Column(columnDefinition = "TEXT")
    val comment: String? = null,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
