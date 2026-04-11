package com.aicrafthub.craft.adapter.outbound.persistence.skill

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface SkillJpaRepository : JpaRepository<SkillJpaEntity, Long> {
    fun findByPublicId(publicId: UUID): SkillJpaEntity?

    fun findByPublicIdAndAuthorId(
        publicId: UUID,
        authorId: Long,
    ): SkillJpaEntity?

    fun findByAuthorId(
        authorId: Long,
        pageable: Pageable,
    ): Page<SkillJpaEntity>

    fun findByAuthorIdAndStatus(
        authorId: Long,
        status: String,
        pageable: Pageable,
    ): Page<SkillJpaEntity>
}
