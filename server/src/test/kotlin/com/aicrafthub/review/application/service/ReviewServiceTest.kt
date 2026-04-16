package com.aicrafthub.review.application.service

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.review.application.dto.review.CreateReviewCommand
import com.aicrafthub.review.application.dto.review.UpdateReviewCommand
import com.aicrafthub.review.application.port.outbound.SkillOwnershipPort
import com.aicrafthub.review.application.port.outbound.review.ReviewerNicknamePort
import com.aicrafthub.review.application.port.outbound.review.SkillRatingUpdatePort
import com.aicrafthub.review.application.port.outbound.review.SkillReviewRepository
import com.aicrafthub.review.application.service.review.ReviewService
import com.aicrafthub.review.domain.exception.DuplicateReviewException
import com.aicrafthub.review.domain.exception.ReviewPermissionDeniedException
import com.aicrafthub.review.domain.exception.SelfReviewException
import com.aicrafthub.review.domain.model.review.Rating
import com.aicrafthub.review.domain.model.review.ReviewId
import com.aicrafthub.review.domain.model.review.SkillReview
import com.aicrafthub.review.domain.model.shared.ReviewErrorCode
import com.aicrafthub.review.domain.service.review.ReviewDomainService
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.context.ApplicationEventPublisher
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.Pageable
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("ReviewService")
class ReviewServiceTest {
    private val reviewRepository = mockk<SkillReviewRepository>()
    private val skillOwnershipPort = mockk<SkillOwnershipPort>()
    private val skillRatingUpdatePort = mockk<SkillRatingUpdatePort>()
    private val reviewerNicknamePort = mockk<ReviewerNicknamePort>()
    private val reviewDomainService = ReviewDomainService()
    private val eventPublisher = mockk<ApplicationEventPublisher>()
    private lateinit var service: ReviewService

    private val skillId = UUID.randomUUID()
    private val reviewerId = UUID.randomUUID()
    private val skillAuthorId = UUID.randomUUID()

    @BeforeEach
    fun setUp() {
        service =
            ReviewService(
                reviewRepository = reviewRepository,
                skillOwnershipPort = skillOwnershipPort,
                skillRatingUpdatePort = skillRatingUpdatePort,
                reviewerNicknamePort = reviewerNicknamePort,
                reviewDomainService = reviewDomainService,
                eventPublisher = eventPublisher,
            )
        justRun { skillRatingUpdatePort.recalculateFromDb(any()) }
        justRun { eventPublisher.publishEvent(any<Any>()) }
    }

    @Nested
    @DisplayName("리뷰 생성")
    inner class CreateReview {
        @Test
        fun `should_createReview_when_validRequest`() {
            val command = createReviewCommand()
            val saved = createTestReview(reviewerId = reviewerId)

            every { skillOwnershipPort.isPublished(skillId) } returns true
            every { skillOwnershipPort.getSkillAuthorId(skillId) } returns skillAuthorId
            every { reviewRepository.existsBySkillIdAndReviewerId(skillId, reviewerId) } returns false
            every { reviewRepository.save(any()) } returns saved
            every { skillOwnershipPort.getSkillTitle(skillId) } returns "테스트 스킬"
            every { reviewerNicknamePort.getNickname(reviewerId) } returns "리뷰어"

            val result = service.execute(command)

            assertEquals(saved.id.value, result.id)
            assertEquals(reviewerId, result.reviewerId)
            verify { reviewRepository.save(any()) }
            verify { skillRatingUpdatePort.recalculateFromDb(skillId) }
        }

        @Test
        fun `should_throw_when_skillNotPublished`() {
            val command = createReviewCommand()

            every { skillOwnershipPort.isPublished(skillId) } returns false

            val ex = assertThrows<BusinessException> { service.execute(command) }
            assertEquals(ReviewErrorCode.SKILL_NOT_PUBLISHED.code, ex.errorCode.code)
        }

        @Test
        fun `should_throw_when_selfReview`() {
            // 리뷰어가 스킬 작성자와 동일한 경우
            val command = createReviewCommand(reviewerId = skillAuthorId)

            every { skillOwnershipPort.isPublished(skillId) } returns true
            every { skillOwnershipPort.getSkillAuthorId(skillId) } returns skillAuthorId

            assertThrows<SelfReviewException> { service.execute(command) }
        }

        @Test
        fun `should_throw_when_duplicateReview`() {
            val command = createReviewCommand()

            every { skillOwnershipPort.isPublished(skillId) } returns true
            every { skillOwnershipPort.getSkillAuthorId(skillId) } returns skillAuthorId
            every { reviewRepository.existsBySkillIdAndReviewerId(skillId, reviewerId) } returns true

            assertThrows<DuplicateReviewException> { service.execute(command) }
        }
    }

    @Nested
    @DisplayName("리뷰 수정")
    inner class UpdateReview {
        @Test
        fun `should_updateReview_when_owner`() {
            val reviewId = UUID.randomUUID()
            val command = UpdateReviewCommand(skillId, reviewId, reviewerId, 4, "수정된 댓글")
            val existing = createTestReview(id = reviewId, reviewerId = reviewerId)
            val updated = existing.update(Rating(4), "수정된 댓글")

            every { reviewRepository.findById(ReviewId(reviewId)) } returns existing
            every { reviewRepository.save(any()) } returns updated
            every { reviewerNicknamePort.getNickname(reviewerId) } returns "리뷰어"

            val result = service.execute(command)

            assertEquals(4, result.rating)
            assertEquals("수정된 댓글", result.comment)
            verify { skillRatingUpdatePort.recalculateFromDb(skillId) }
        }

        @Test
        fun `should_throw_when_notOwnerUpdate`() {
            val reviewId = UUID.randomUUID()
            val otherUserId = UUID.randomUUID()
            val command = UpdateReviewCommand(skillId, reviewId, otherUserId, 3, "다른 사람 수정")
            val existing = createTestReview(id = reviewId, reviewerId = reviewerId)

            every { reviewRepository.findById(ReviewId(reviewId)) } returns existing

            assertThrows<ReviewPermissionDeniedException> { service.execute(command) }
        }

        @Test
        fun `should_throw_when_reviewNotFoundOnUpdate`() {
            val reviewId = UUID.randomUUID()
            val command = UpdateReviewCommand(skillId, reviewId, reviewerId, 3, null)

            every { reviewRepository.findById(ReviewId(reviewId)) } returns null

            val ex = assertThrows<BusinessException> { service.execute(command) }
            assertEquals(ReviewErrorCode.REVIEW_NOT_FOUND.code, ex.errorCode.code)
        }
    }

    @Nested
    @DisplayName("리뷰 삭제")
    inner class DeleteReview {
        @Test
        fun `should_deleteReview_when_owner`() {
            val reviewId = UUID.randomUUID()
            val existing = createTestReview(id = reviewId, reviewerId = reviewerId)

            every { reviewRepository.findById(ReviewId(reviewId)) } returns existing
            justRun { reviewRepository.delete(existing) }

            service.execute(skillId, reviewId, reviewerId)

            verify { reviewRepository.delete(existing) }
            verify { skillRatingUpdatePort.recalculateFromDb(skillId) }
        }

        @Test
        fun `should_throw_when_notOwnerDelete`() {
            val reviewId = UUID.randomUUID()
            val otherUserId = UUID.randomUUID()
            val existing = createTestReview(id = reviewId, reviewerId = reviewerId)

            every { reviewRepository.findById(ReviewId(reviewId)) } returns existing

            assertThrows<ReviewPermissionDeniedException> {
                service.execute(skillId, reviewId, otherUserId)
            }
        }
    }

    @Nested
    @DisplayName("리뷰 목록 조회")
    inner class GetReviews {
        @Test
        fun `should_getReviews_when_pagination`() {
            val reviews =
                listOf(
                    createTestReview(reviewerId = reviewerId),
                    createTestReview(reviewerId = UUID.randomUUID()),
                )
            val page = PageImpl(reviews)
            val nicknameMap = reviews.associate { it.reviewerId to "닉네임_${it.reviewerId}" }

            every { reviewRepository.findBySkillId(eq(skillId), any<Pageable>()) } returns page
            every { reviewerNicknamePort.getNicknames(any()) } returns nicknameMap

            val result = service.getBySkillId(skillId, 0, 20)

            assertEquals(2, result.content.size)
        }
    }

    // --- 헬퍼 ---

    private fun createReviewCommand(
        skillId: UUID = this.skillId,
        reviewerId: UUID = this.reviewerId,
        rating: Int = 5,
        comment: String? = "좋아요",
    ) = CreateReviewCommand(skillId, reviewerId, rating, comment)

    private fun createTestReview(
        id: UUID = UUID.randomUUID(),
        skillId: UUID = this.skillId,
        reviewerId: UUID = this.reviewerId,
        rating: Int = 5,
        comment: String? = "좋아요",
    ) = SkillReview(
        id = ReviewId(id),
        skillId = skillId,
        reviewerId = reviewerId,
        rating = Rating(rating),
        comment = comment,
        createdAt = Instant.now(),
        updatedAt = Instant.now(),
    )
}
