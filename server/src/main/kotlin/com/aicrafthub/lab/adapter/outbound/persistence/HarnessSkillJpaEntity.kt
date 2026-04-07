package com.aicrafthub.lab.adapter.outbound.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

@Entity
@Table(name = "harness_skills")
class HarnessSkillJpaEntity(
    @Id
    val id: UUID = UUID.randomUUID(),
    @Column(name = "harness_id", nullable = false)
    val harnessId: UUID,
    @Column(name = "skill_id", nullable = false)
    val skillId: UUID,
    @Column(name = "order_index", nullable = false)
    val orderIndex: Int,
    @Column(nullable = false, columnDefinition = "JSONB DEFAULT '{}'")
    val configuration: String = "{}",
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
)
