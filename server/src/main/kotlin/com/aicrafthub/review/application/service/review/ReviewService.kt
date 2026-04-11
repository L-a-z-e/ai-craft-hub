package com.aicrafthub.review.application.service.review

import com.aicrafthub.common.adapter.config.CacheConfig
import com.aicrafthub.common.domain.event.ReviewCreatedEvent
import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.review.application.dto.review.CreateReviewCommand
import com.aicrafthub.review.application.dto.review.ReviewResult
import com.aicrafthub.review.application.dto.review.UpdateReviewCommand
import com.aicrafthub.review.application.port.inbound.review.CreateReviewUseCase
import com.aicrafthub.review.application.port.inbound.review.DeleteReviewUseCase
import com.aicrafthub.review.application.port.inbound.review.GetReviewsUseCase
import com.aicrafthub.review.application.port.inbound.review.UpdateReviewUseCase
import com.aicrafthub.review.application.port.outbound.SkillOwnershipPort
import com.aicrafthub.review.application.port.outbound.review.ReviewerNicknamePort
import com.aicrafthub.review.application.port.outbound.review.SkillRatingUpdatePort
import com.aicrafthub.review.application.port.outbound.review.SkillReviewRepository
import com.aicrafthub.review.domain.exception.DuplicateReviewException
import com.aicrafthub.review.domain.exception.ReviewPermissionDeniedException
import com.aicrafthub.review.domain.model.review.Rating
import com.aicrafthub.review.domain.model.review.ReviewId
import com.aicrafthub.review.domain.model.review.SkillReview
import com.aicrafthub.review.domain.model.shared.ReviewErrorCode
import com.aicrafthub.review.domain.service.review.ReviewDomainService
import org.springframework.cache.annotation.CacheEvict
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class ReviewService(
    private val reviewRepository: SkillReviewRepository,
    private val skillOwnershipPort: SkillOwnershipPort,
    private val skillRatingUpdatePort: SkillRatingUpdatePort,
    private val reviewerNicknamePort: ReviewerNicknamePort,
    private val reviewDomainService: ReviewDomainService,
    private val eventPublisher: ApplicationEventPublisher,
) : CreateReviewUseCase,
    GetReviewsUseCase,
    UpdateReviewUseCase,
    DeleteReviewUseCase {
    @CacheEvict(cacheNames = [CacheConfig.SKILL_DETAIL], key = "#command.skillId")
    override fun execute(command: CreateReviewCommand): ReviewResult {
        // 1. PUBLISHED 확인
        if (!skillOwnershipPort.isPublished(command.skillId)) {
            throw BusinessException(ReviewErrorCode.SKILL_NOT_PUBLISHED)
        }
        // 2. 자가 리뷰 방지
        val authorId =
            skillOwnershipPort.getSkillAuthorId(command.skillId)
                ?: throw BusinessException(ReviewErrorCode.SKILL_NOT_FOUND)
        reviewDomainService.validateNotSelfReview(authorId, command.reviewerId)
        // 3. 중복 리뷰 방지
        if (reviewRepository.existsBySkillIdAndReviewerId(command.skillId, command.reviewerId)) {
            throw DuplicateReviewException(command.skillId)
        }
        // 4. 생성 + 저장
        val review = SkillReview.create(command.skillId, command.reviewerId, command.rating, command.comment)
        val saved = reviewRepository.save(review)
        // 5. 평점 재계산 (DB 집계)
        skillRatingUpdatePort.recalculateFromDb(command.skillId)
        val nickname = reviewerNicknamePort.getNickname(command.reviewerId)

        // 6. 리뷰 작성 이벤트 발행
        val skillTitle = skillOwnershipPort.getSkillTitle(command.skillId) ?: "Unknown"
        eventPublisher.publishEvent(
            ReviewCreatedEvent(
                reviewId = saved.id.value,
                skillId = command.skillId,
                skillAuthorId = authorId,
                reviewerId = command.reviewerId,
                reviewerNickname = nickname ?: "Unknown",
                skillTitle = skillTitle,
                rating = command.rating,
            ),
        )

        return ReviewResult.from(saved, nickname)
    }

    @Transactional(readOnly = true)
    override fun getBySkillId(
        skillId: UUID,
        page: Int,
        size: Int,
    ): Page<ReviewResult> {
        val pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        val reviews = reviewRepository.findBySkillId(skillId, pageable)
        val reviewerIds = reviews.content.map { it.reviewerId }.distinct()
        val nicknames = reviewerNicknamePort.getNicknames(reviewerIds)
        return reviews.map { ReviewResult.from(it, nicknames[it.reviewerId]) }
    }

    @CacheEvict(cacheNames = [CacheConfig.SKILL_DETAIL], key = "#command.skillId")
    override fun execute(command: UpdateReviewCommand): ReviewResult {
        val review =
            reviewRepository.findById(ReviewId(command.reviewId))
                ?: throw BusinessException(ReviewErrorCode.REVIEW_NOT_FOUND)
        if (review.reviewerId != command.reviewerId) {
            throw ReviewPermissionDeniedException(command.reviewId)
        }
        val updated = review.update(Rating(command.rating), command.comment)
        val saved = reviewRepository.save(updated)
        skillRatingUpdatePort.recalculateFromDb(command.skillId)
        val nickname = reviewerNicknamePort.getNickname(command.reviewerId)
        return ReviewResult.from(saved, nickname)
    }

    @CacheEvict(cacheNames = [CacheConfig.SKILL_DETAIL], key = "#skillId")
    override fun execute(
        skillId: UUID,
        reviewId: UUID,
        reviewerId: UUID,
    ) {
        val review =
            reviewRepository.findById(ReviewId(reviewId))
                ?: throw BusinessException(ReviewErrorCode.REVIEW_NOT_FOUND)
        if (review.reviewerId != reviewerId) {
            throw ReviewPermissionDeniedException(reviewId)
        }
        reviewRepository.delete(review)
        skillRatingUpdatePort.recalculateFromDb(skillId)
    }
}
