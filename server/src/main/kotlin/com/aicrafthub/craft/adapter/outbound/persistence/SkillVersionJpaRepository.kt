package com.aicrafthub.craft.adapter.outbound.persistence

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface SkillVersionJpaRepository : JpaRepository<SkillVersionJpaEntity, UUID> {
    fun findBySkillIdOrderByCreatedAtDesc(skillId: UUID): List<SkillVersionJpaEntity>

    fun existsBySkillIdAndVersion(
        skillId: UUID,
        version: String,
    ): Boolean
}
