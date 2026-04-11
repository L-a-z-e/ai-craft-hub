package com.aicrafthub.craft.adapter.outbound.persistence.version

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant

/**
 * 스킬 버전 JPA 엔티티.
 */
@Entity
@Table(name = "skill_versions")
class SkillVersionJpaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,
    @Column(name = "skill_id", nullable = false)
    val skillId: Long,
    @Column(nullable = false, length = 20)
    val version: String,
    @Column(nullable = false, columnDefinition = "TEXT")
    val content: String,
    @Column(columnDefinition = "TEXT")
    val changelog: String? = null,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
)
