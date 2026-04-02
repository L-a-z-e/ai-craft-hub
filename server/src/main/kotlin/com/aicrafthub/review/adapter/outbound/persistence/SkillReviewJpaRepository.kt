package com.aicrafthub.review.adapter.outbound.persistence

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface SkillReviewJpaRepository : JpaRepository<SkillReviewJpaEntity, UUID> {
    fun findBySkillId(
        skillId: UUID,
        pageable: Pageable,
    ): Page<SkillReviewJpaEntity>

    fun findAllBySkillId(skillId: UUID): List<SkillReviewJpaEntity>

    fun existsBySkillIdAndReviewerId(
        skillId: UUID,
        reviewerId: UUID,
    ): Boolean
}
