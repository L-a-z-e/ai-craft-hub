package com.aicrafthub.craft.adapter.outbound.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

/**
 * 스킬 컴포넌트 JPA 엔티티.
 */
@Entity
@Table(name = "skill_components")
class SkillComponentJpaEntity(
    @Id
    val id: UUID,
    @Column(name = "skill_id", nullable = false)
    val skillId: UUID,
    @Column(nullable = false, length = 20)
    val type: String,
    @Column(nullable = false, columnDefinition = "TEXT")
    val content: String,
    @Column(name = "order_index", nullable = false)
    val orderIndex: Int = 0,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
