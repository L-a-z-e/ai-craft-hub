package com.aicrafthub.review.adapter.outbound.persistence

import com.aicrafthub.review.adapter.outbound.persistence.review.SkillReviewMapper
import com.aicrafthub.review.domain.model.review.Rating
import com.aicrafthub.review.domain.model.review.ReviewId
import com.aicrafthub.review.domain.model.review.SkillReview
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("SkillReviewMapper Round-trip")
class SkillReviewMapperTest {
    private val mapper = SkillReviewMapper()

    @Test
    fun `should_preserveAllFields_when_roundTrip`() {
        val publicId = UUID.randomUUID()
        val skillPublicId = UUID.randomUUID()
        val skillInternalId = 13L
        val reviewerPublicId = UUID.randomUUID()
        val reviewerInternalId = 23L
        val now = Instant.now()

        val original =
            SkillReview(
                id = ReviewId(publicId),
                internalId = 66L,
                skillId = skillPublicId,
                reviewerId = reviewerPublicId,
                rating = Rating(5),
                comment = "정말 유용한 스킬입니다. 적극 추천합니다!",
                createdAt = now,
                updatedAt = now,
            )

        // domain → entity (internal IDs 주입)
        val entity =
            with(mapper) {
                original.toJpaEntity(
                    skillInternalId = skillInternalId,
                    reviewerInternalId = reviewerInternalId,
                )
            }

        // entity → domain (public IDs 주입)
        val result =
            with(mapper) {
                entity.toDomain(
                    skillPublicId = skillPublicId,
                    reviewerPublicId = reviewerPublicId,
                )
            }

        assertEquals(original.id, result.id)
        assertEquals(original.internalId, result.internalId)
        assertEquals(original.skillId, result.skillId)
        assertEquals(original.reviewerId, result.reviewerId)
        assertEquals(original.rating, result.rating)
        assertEquals(original.comment, result.comment)
        assertEquals(original.createdAt, result.createdAt)
        assertEquals(original.updatedAt, result.updatedAt)
    }

    @Test
    fun `should_preserveAllRatings_when_roundTrip`() {
        val skillPublicId = UUID.randomUUID()
        val reviewerPublicId = UUID.randomUUID()
        val now = Instant.now()

        (1..5).forEach { ratingValue ->
            val original =
                SkillReview(
                    id = ReviewId(UUID.randomUUID()),
                    internalId = ratingValue.toLong(),
                    skillId = skillPublicId,
                    reviewerId = reviewerPublicId,
                    rating = Rating(ratingValue),
                    comment = null,
                    createdAt = now,
                    updatedAt = now,
                )

            val entity = with(mapper) { original.toJpaEntity(skillInternalId = 1L, reviewerInternalId = 1L) }
            val result =
                with(mapper) { entity.toDomain(skillPublicId = skillPublicId, reviewerPublicId = reviewerPublicId) }

            assertEquals(ratingValue, result.rating.value, "Rating $ratingValue 보존 실패")
        }
    }

    @Test
    fun `should_preserveNullComment_when_roundTrip`() {
        val publicId = UUID.randomUUID()
        val skillPublicId = UUID.randomUUID()
        val reviewerPublicId = UUID.randomUUID()
        val now = Instant.now()

        val original =
            SkillReview(
                id = ReviewId(publicId),
                internalId = 1L,
                skillId = skillPublicId,
                reviewerId = reviewerPublicId,
                rating = Rating(3),
                comment = null,
                createdAt = now,
                updatedAt = now,
            )

        val entity = with(mapper) { original.toJpaEntity(skillInternalId = 1L, reviewerInternalId = 1L) }
        val result =
            with(mapper) { entity.toDomain(skillPublicId = skillPublicId, reviewerPublicId = reviewerPublicId) }

        assertEquals(original.comment, result.comment)
    }
}
