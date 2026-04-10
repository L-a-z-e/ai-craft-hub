package com.aicrafthub.review.adapter.outbound.persistence.review

import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface SkillReviewJpaRepository : JpaRepository<SkillReviewJpaEntity, Long> {
    fun findByPublicId(publicId: UUID): SkillReviewJpaEntity?

    fun findBySkillId(
        skillId: Long,
        pageable: Pageable,
    ): Page<SkillReviewJpaEntity>

    fun findAllBySkillId(skillId: Long): List<SkillReviewJpaEntity>

    fun existsBySkillIdAndReviewerId(
        skillId: Long,
        reviewerId: Long,
    ): Boolean
}
