package com.aicrafthub.review.adapter.outbound.persistence

import com.aicrafthub.review.application.port.outbound.SkillReviewRepository
import com.aicrafthub.review.domain.model.ReviewId
import com.aicrafthub.review.domain.model.SkillReview
import org.springframework.data.domain.Page
import org.springframework.data.domain.Pageable
import org.springframework.stereotype.Repository
import java.util.UUID

@Repository
class SkillReviewRepositoryAdapter(
    private val jpaRepository: SkillReviewJpaRepository,
) : SkillReviewRepository {
    override fun save(review: SkillReview): SkillReview {
        val entity = SkillReviewMapper.toJpaEntity(review)
        val saved = jpaRepository.save(entity)
        return SkillReviewMapper.toDomain(saved)
    }

    override fun findById(id: ReviewId): SkillReview? =
        jpaRepository.findById(id.value).orElse(null)?.let { SkillReviewMapper.toDomain(it) }

    override fun findBySkillId(
        skillId: UUID,
        pageable: Pageable,
    ): Page<SkillReview> = jpaRepository.findBySkillId(skillId, pageable).map { SkillReviewMapper.toDomain(it) }

    override fun findAllBySkillId(skillId: UUID): List<SkillReview> =
        jpaRepository.findAllBySkillId(skillId).map { SkillReviewMapper.toDomain(it) }

    override fun existsBySkillIdAndReviewerId(
        skillId: UUID,
        reviewerId: UUID,
    ): Boolean = jpaRepository.existsBySkillIdAndReviewerId(skillId, reviewerId)

    override fun delete(review: SkillReview) {
        jpaRepository.deleteById(review.id.value)
    }
}
