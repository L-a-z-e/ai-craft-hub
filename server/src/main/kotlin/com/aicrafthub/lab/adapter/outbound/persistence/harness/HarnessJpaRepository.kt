package com.aicrafthub.lab.adapter.outbound.persistence.harness

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface HarnessJpaRepository : JpaRepository<HarnessJpaEntity, Long> {
    fun findByPublicId(publicId: UUID): HarnessJpaEntity?
}

interface HarnessSkillJpaRepository : JpaRepository<HarnessSkillJpaEntity, HarnessSkillId> {
    fun deleteByHarnessId(harnessId: Long)

    fun findByHarnessIdOrderByOrderIndex(harnessId: Long): List<HarnessSkillJpaEntity>
}
