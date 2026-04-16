package com.aicrafthub.review.integration

import com.aicrafthub.auth.application.dto.shared.RegisterCommand
import com.aicrafthub.auth.application.port.inbound.user.RegisterUseCase
import com.aicrafthub.auth.integration.IntegrationTestBase
import com.aicrafthub.craft.application.dto.component.CreateComponentCommand
import com.aicrafthub.craft.application.dto.skill.CreateSkillCommand
import com.aicrafthub.craft.application.dto.skill.PublishSkillCommand
import com.aicrafthub.craft.application.port.inbound.component.ManageComponentUseCase
import com.aicrafthub.craft.application.port.inbound.skill.CreateSkillUseCase
import com.aicrafthub.craft.application.port.inbound.skill.PublishSkillUseCase
import com.aicrafthub.review.application.dto.review.CreateReviewCommand
import com.aicrafthub.review.application.port.inbound.review.CreateReviewUseCase
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient
import java.util.UUID

/**
 * Review/Report 도메인 HTTP API 통합 테스트.
 * WebTestClient로 실제 HTTP 요청을 보내 Security 필터 체인 포함 검증한다.
 */
@Suppress("NonAsciiCharacters")
@DisplayName("Review API 통합 테스트")
class ReviewApiIntegrationTest : IntegrationTestBase() {
    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var registerUseCase: RegisterUseCase

    @Autowired
    private lateinit var createSkillUseCase: CreateSkillUseCase

    @Autowired
    private lateinit var publishSkillUseCase: PublishSkillUseCase

    @Autowired
    private lateinit var manageComponentUseCase: ManageComponentUseCase

    @Autowired
    private lateinit var createReviewUseCase: CreateReviewUseCase

    private val client: WebTestClient by lazy {
        WebTestClient
            .bindToServer()
            .baseUrl("http://localhost:$port")
            .build()
    }

    // --- 헬퍼 ---

    private fun registerAndGetToken(): Pair<UUID, String> {
        val suffix = System.nanoTime().mod(1_000_000_000L)
        val result =
            registerUseCase.register(
                RegisterCommand(
                    email = "review-$suffix@test.com",
                    password = "Test1234!",
                    nickname = "rv$suffix",
                ),
            )
        return Pair(result.user.id.value, result.accessToken)
    }

    private fun createPublishedSkill(authorId: UUID): UUID {
        val skill =
            createSkillUseCase.create(
                command =
                    CreateSkillCommand(
                        title = "리뷰 테스트 스킬 ${System.nanoTime()}",
                        description = "API 통합 테스트용 스킬입니다.",
                        tags = listOf("review-test"),
                        license = "FREE_OPEN",
                    ),
                authorId = authorId,
            )
        manageComponentUseCase.createComponent(
            command =
                CreateComponentCommand(
                    skillId = skill.id,
                    type = "PROMPT",
                    content = "리뷰 통합 테스트용 프롬프트 컴포넌트입니다.",
                    orderIndex = 0,
                ),
            authorId = authorId,
        )
        publishSkillUseCase.publish(
            command = PublishSkillCommand(skillId = skill.id),
            authorId = authorId,
        )
        return skill.id
    }

    private fun createReviewDirect(
        skillId: UUID,
        reviewerId: UUID,
        rating: Int = 5,
        comment: String? = "좋은 스킬입니다",
    ): UUID =
        createReviewUseCase
            .execute(
                CreateReviewCommand(
                    skillId = skillId,
                    reviewerId = reviewerId,
                    rating = rating,
                    comment = comment,
                ),
            ).id

    // --- 리뷰 목록 조회 ---

    @Nested
    @DisplayName("리뷰 목록 GET /api/v1/skills/{skillId}/reviews")
    inner class GetReviews {
        @Test
        fun `should_getReviews_when_public`() {
            val (authorId, _) = registerAndGetToken()
            val skillId = createPublishedSkill(authorId)
            val (reviewerId, _) = registerAndGetToken()
            createReviewDirect(skillId, reviewerId)

            client
                .get()
                .uri("/api/v1/skills/$skillId/reviews")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.items")
                .isArray
                .jsonPath("$.data.items.length()")
                .isEqualTo(1)
                .jsonPath("$.data.page")
                .isEqualTo(0)
                .jsonPath("$.data.totalElements")
                .isEqualTo(1)
        }

        @Test
        fun `should_getReviews_when_noReviews`() {
            val (authorId, _) = registerAndGetToken()
            val skillId = createPublishedSkill(authorId)

            client
                .get()
                .uri("/api/v1/skills/$skillId/reviews")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.items")
                .isArray
                .jsonPath("$.data.totalElements")
                .isEqualTo(0)
        }
    }

    // --- 리뷰 작성 ---

    @Nested
    @DisplayName("리뷰 작성 POST /api/v1/skills/{skillId}/reviews")
    inner class CreateReview {
        @Test
        fun `should_createReview_when_authenticated`() {
            val (authorId, _) = registerAndGetToken()
            val skillId = createPublishedSkill(authorId)
            val (_, reviewerToken) = registerAndGetToken()

            client
                .post()
                .uri("/api/v1/skills/$skillId/reviews")
                .header("Authorization", "Bearer $reviewerToken")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "rating" to 5,
                        "comment" to "매우 유용한 스킬입니다",
                    ),
                ).exchange()
                .expectStatus()
                .isCreated
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.rating")
                .isEqualTo(5)
                .jsonPath("$.data.comment")
                .isEqualTo("매우 유용한 스킬입니다")
        }

        @Test
        fun `should_failCreateReview_when_selfReview`() {
            // 스킬 소유자가 본인 스킬에 리뷰를 작성하면 403
            val (authorId, authorToken) = registerAndGetToken()
            val skillId = createPublishedSkill(authorId)

            client
                .post()
                .uri("/api/v1/skills/$skillId/reviews")
                .header("Authorization", "Bearer $authorToken")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "rating" to 5,
                        "comment" to "내 스킬 자가 리뷰 시도",
                    ),
                ).exchange()
                .expectStatus()
                .isForbidden
        }

        @Test
        fun `should_failCreateReview_when_duplicate`() {
            val (authorId, _) = registerAndGetToken()
            val skillId = createPublishedSkill(authorId)
            val (reviewerId, reviewerToken) = registerAndGetToken()
            // 첫 번째 리뷰 작성 (UseCase 직접 호출)
            createReviewDirect(skillId, reviewerId)

            // 두 번째 리뷰 작성 → 409 Conflict
            client
                .post()
                .uri("/api/v1/skills/$skillId/reviews")
                .header("Authorization", "Bearer $reviewerToken")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "rating" to 3,
                        "comment" to "중복 리뷰 시도",
                    ),
                ).exchange()
                .expectStatus()
                .isEqualTo(409)
        }

        @Test
        fun `should_failCreateReview_when_unauthenticated`() {
            val (authorId, _) = registerAndGetToken()
            val skillId = createPublishedSkill(authorId)

            client
                .post()
                .uri("/api/v1/skills/$skillId/reviews")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "rating" to 4,
                        "comment" to "비인증 리뷰 시도",
                    ),
                ).exchange()
                .expectStatus()
                .isUnauthorized
        }
    }

    // --- 리뷰 수정 ---

    @Nested
    @DisplayName("리뷰 수정 PUT /api/v1/skills/{skillId}/reviews/{reviewId}")
    inner class UpdateReview {
        @Test
        fun `should_updateReview_when_author`() {
            val (authorId, _) = registerAndGetToken()
            val skillId = createPublishedSkill(authorId)
            val (reviewerId, reviewerToken) = registerAndGetToken()
            val reviewId = createReviewDirect(skillId, reviewerId, rating = 5, comment = "초기 리뷰")

            client
                .put()
                .uri("/api/v1/skills/$skillId/reviews/$reviewId")
                .header("Authorization", "Bearer $reviewerToken")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "rating" to 4,
                        "comment" to "수정된 리뷰 내용",
                    ),
                ).exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.rating")
                .isEqualTo(4)
                .jsonPath("$.data.comment")
                .isEqualTo("수정된 리뷰 내용")
        }

        @Test
        fun `should_failUpdate_when_notAuthor`() {
            val (authorId, _) = registerAndGetToken()
            val skillId = createPublishedSkill(authorId)
            val (reviewerId, _) = registerAndGetToken()
            val reviewId = createReviewDirect(skillId, reviewerId)
            // 다른 사용자의 토큰으로 수정 시도
            val (_, otherToken) = registerAndGetToken()

            client
                .put()
                .uri("/api/v1/skills/$skillId/reviews/$reviewId")
                .header("Authorization", "Bearer $otherToken")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "rating" to 1,
                        "comment" to "타인 리뷰 수정 시도",
                    ),
                ).exchange()
                .expectStatus()
                .isForbidden
        }
    }

    // --- 리뷰 삭제 ---

    @Nested
    @DisplayName("리뷰 삭제 DELETE /api/v1/skills/{skillId}/reviews/{reviewId}")
    inner class DeleteReview {
        @Test
        fun `should_deleteReview_when_author`() {
            val (authorId, _) = registerAndGetToken()
            val skillId = createPublishedSkill(authorId)
            val (reviewerId, reviewerToken) = registerAndGetToken()
            val reviewId = createReviewDirect(skillId, reviewerId)

            client
                .delete()
                .uri("/api/v1/skills/$skillId/reviews/$reviewId")
                .header("Authorization", "Bearer $reviewerToken")
                .exchange()
                .expectStatus()
                .isNoContent
        }

        @Test
        fun `should_failDelete_when_unauthenticated`() {
            val (authorId, _) = registerAndGetToken()
            val skillId = createPublishedSkill(authorId)
            val (reviewerId, _) = registerAndGetToken()
            val reviewId = createReviewDirect(skillId, reviewerId)

            client
                .delete()
                .uri("/api/v1/skills/$skillId/reviews/$reviewId")
                .exchange()
                .expectStatus()
                .isUnauthorized
        }
    }

    // --- 신고 ---

    @Nested
    @DisplayName("신고 POST /api/v1/reports")
    inner class CreateReport {
        @Test
        fun `should_createReport_when_authenticated`() {
            val (authorId, _) = registerAndGetToken()
            val skillId = createPublishedSkill(authorId)
            val (_, reporterToken) = registerAndGetToken()

            client
                .post()
                .uri("/api/v1/reports")
                .header("Authorization", "Bearer $reporterToken")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "skillId" to skillId.toString(),
                        "reason" to "SPAM",
                        "description" to "스팸 콘텐츠입니다",
                    ),
                ).exchange()
                .expectStatus()
                .isCreated
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.skillId")
                .isEqualTo(skillId.toString())
                .jsonPath("$.data.reason")
                .isEqualTo("SPAM")
                .jsonPath("$.data.status")
                .isEqualTo("PENDING")
        }

        @Test
        fun `should_failCreateReport_when_unauthenticated`() {
            val (authorId, _) = registerAndGetToken()
            val skillId = createPublishedSkill(authorId)

            client
                .post()
                .uri("/api/v1/reports")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "skillId" to skillId.toString(),
                        "reason" to "SPAM",
                    ),
                ).exchange()
                .expectStatus()
                .isUnauthorized
        }

        @Test
        fun `should_failCreateReport_when_invalidReason`() {
            val (authorId, _) = registerAndGetToken()
            val skillId = createPublishedSkill(authorId)
            val (_, reporterToken) = registerAndGetToken()

            client
                .post()
                .uri("/api/v1/reports")
                .header("Authorization", "Bearer $reporterToken")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "skillId" to skillId.toString(),
                        "reason" to "INVALID_REASON",
                    ),
                ).exchange()
                .expectStatus()
                .isBadRequest
        }
    }
}
