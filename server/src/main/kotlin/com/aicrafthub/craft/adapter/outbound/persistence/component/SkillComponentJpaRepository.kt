package com.aicrafthub.craft.adapter.outbound.persistence.component

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface SkillComponentJpaRepository : JpaRepository<SkillComponentJpaEntity, Long> {
    fun findByPublicId(publicId: UUID): SkillComponentJpaEntity?

    fun findBySkillIdOrderByOrderIndex(skillId: Long): List<SkillComponentJpaEntity>

    fun deleteBySkillId(skillId: Long)
}
