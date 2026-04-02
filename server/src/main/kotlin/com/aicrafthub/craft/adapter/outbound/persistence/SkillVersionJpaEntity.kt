package com.aicrafthub.craft.adapter.outbound.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

/**
 * 스킬 버전 JPA 엔티티.
 */
@Entity
@Table(name = "skill_versions")
class SkillVersionJpaEntity(
    @Id
    val id: UUID,
    @Column(name = "skill_id", nullable = false)
    val skillId: UUID,
    @Column(nullable = false, length = 20)
    val version: String,
    @Column(nullable = false, columnDefinition = "TEXT")
    val content: String,
    @Column(columnDefinition = "TEXT")
    val changelog: String? = null,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
)
