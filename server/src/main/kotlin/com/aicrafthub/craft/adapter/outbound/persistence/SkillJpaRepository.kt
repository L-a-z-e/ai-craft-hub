package com.aicrafthub.craft.adapter.outbound.persistence

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface SkillJpaRepository : JpaRepository<SkillJpaEntity, UUID> {
    fun findByAuthorId(
        authorId: UUID,
        pageable: Pageable,
    ): Page<SkillJpaEntity>

    fun findByAuthorIdAndStatus(
        authorId: UUID,
        status: String,
        pageable: Pageable,
    ): Page<SkillJpaEntity>

    fun findByIdAndAuthorId(
        id: UUID,
        authorId: UUID,
    ): SkillJpaEntity?
}
