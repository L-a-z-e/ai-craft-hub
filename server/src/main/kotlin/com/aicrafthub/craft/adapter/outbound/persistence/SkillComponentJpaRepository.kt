package com.aicrafthub.craft.adapter.outbound.persistence

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface SkillComponentJpaRepository : JpaRepository<SkillComponentJpaEntity, UUID> {
    fun findBySkillIdOrderByOrderIndex(skillId: UUID): List<SkillComponentJpaEntity>

    fun deleteBySkillId(skillId: UUID)
}
