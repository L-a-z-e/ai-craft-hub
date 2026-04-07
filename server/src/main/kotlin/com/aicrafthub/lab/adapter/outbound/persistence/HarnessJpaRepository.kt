package com.aicrafthub.lab.adapter.outbound.persistence

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface HarnessJpaRepository : JpaRepository<HarnessJpaEntity, UUID>

interface HarnessSkillJpaRepository : JpaRepository<HarnessSkillJpaEntity, UUID> {
    fun deleteByHarnessId(harnessId: UUID)

    fun findByHarnessIdOrderByOrderIndex(harnessId: UUID): List<HarnessSkillJpaEntity>
}
