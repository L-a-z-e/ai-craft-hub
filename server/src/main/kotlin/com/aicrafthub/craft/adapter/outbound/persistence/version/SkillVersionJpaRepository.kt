package com.aicrafthub.craft.adapter.outbound.persistence.version

import org.springframework.data.jpa.repository.JpaRepository

interface SkillVersionJpaRepository : JpaRepository<SkillVersionJpaEntity, Long> {
    fun findBySkillIdOrderByCreatedAtDesc(skillId: Long): List<SkillVersionJpaEntity>

    fun existsBySkillIdAndVersion(
        skillId: Long,
        version: String,
    ): Boolean
}
