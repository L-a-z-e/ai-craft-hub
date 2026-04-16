package com.aicrafthub.community.integration

import com.aicrafthub.auth.application.dto.shared.RegisterCommand
import com.aicrafthub.auth.application.port.inbound.user.RegisterUseCase
import com.aicrafthub.auth.integration.IntegrationTestBase
import com.aicrafthub.craft.application.dto.component.CreateComponentCommand
import com.aicrafthub.craft.application.dto.skill.CreateSkillCommand
import com.aicrafthub.craft.application.dto.skill.PublishSkillCommand
import com.aicrafthub.craft.application.port.inbound.component.ManageComponentUseCase
import com.aicrafthub.craft.application.port.inbound.skill.CreateSkillUseCase
import com.aicrafthub.craft.application.port.inbound.skill.PublishSkillUseCase
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient
import java.util.UUID

/**
 * Community 도메인 HTTP API 통합 테스트.
 * 팔로우/언팔로우/피드, 토론(질문·답변·채택) 전 흐름을 WebTestClient로 검증한다.
 */
@Suppress("NonAsciiCharacters")
@DisplayName("Community API 통합 테스트")
class CommunityApiIntegrationTest : IntegrationTestBase() {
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

    private val client: WebTestClient by lazy {
        WebTestClient
            .bindToServer()
            .baseUrl("http://localhost:$port")
            .build()
    }

    // --- 헬퍼 ---

    private fun registerAndGetToken(prefix: String = "community"): Pair<UUID, String> {
        val suffix = System.nanoTime() % 1_000_000_000L
        val result =
            registerUseCase.register(
                RegisterCommand(
                    email = "$prefix-$suffix@test.com",
                    password = "Test1234!",
                    nickname = "${prefix.take(3)}$suffix",
                ),
            )
        return Pair(result.user.id.value, result.accessToken)
    }

    private fun createPublishedSkill(authorId: UUID): UUID {
        val skill =
            createSkillUseCase.create(
                command =
                    CreateSkillCommand(
                        title = "커뮤니티 테스트 스킬 ${System.nanoTime()}",
                        description = "커뮤니티 통합 테스트용 스킬",
                        tags = listOf("community", "test"),
                        license = "FREE_OPEN",
                    ),
                authorId = authorId,
            )
        manageComponentUseCase.createComponent(
            command =
                CreateComponentCommand(
                    skillId = skill.id,
                    type = "PROMPT",
                    content = "커뮤니티 테스트용 프롬프트 컴포넌트입니다.",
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

    // =========================================================================
    // 팔로우 API
    // =========================================================================

    @Nested
    @DisplayName("팔로우 POST /api/v1/community/follows/{userId}")
    inner class Follow {
        @Test
        fun `should_follow_when_authenticated`() {
            val (_, tokenA) = registerAndGetToken("follower")
            val (userBId, _) = registerAndGetToken("following")

            client
                .post()
                .uri("/api/v1/community/follows/$userBId")
                .header("Authorization", "Bearer $tokenA")
                .exchange()
                .expectStatus()
                .isCreated
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
        }

        @Test
        fun `should_failFollow_when_selfFollow`() {
            val (userAId, tokenA) = registerAndGetToken("selffollow")

            client
                .post()
                .uri("/api/v1/community/follows/$userAId")
                .header("Authorization", "Bearer $tokenA")
                .exchange()
                .expectStatus()
                .isForbidden
        }

        @Test
        fun `should_failFollow_when_unauthenticated`() {
            val targetId = UUID.randomUUID()

            client
                .post()
                .uri("/api/v1/community/follows/$targetId")
                .exchange()
                .expectStatus()
                .isUnauthorized
        }
    }

    @Nested
    @DisplayName("언팔로우 DELETE /api/v1/community/follows/{userId}")
    inner class Unfollow {
        @Test
        fun `should_unfollow_when_following`() {
            val (_, tokenA) = registerAndGetToken("unfollow")
            val (userBId, _) = registerAndGetToken("unfollowing")

            // 팔로우 후 언팔로우
            client
                .post()
                .uri("/api/v1/community/follows/$userBId")
                .header("Authorization", "Bearer $tokenA")
                .exchange()
                .expectStatus()
                .isCreated

            client
                .delete()
                .uri("/api/v1/community/follows/$userBId")
                .header("Authorization", "Bearer $tokenA")
                .exchange()
                .expectStatus()
                .isNoContent
        }

        @Test
        fun `should_failUnfollow_when_notFollowing`() {
            val (_, tokenA) = registerAndGetToken("unfollowNotFol")
            val (userBId, _) = registerAndGetToken("unfollowTarget")

            client
                .delete()
                .uri("/api/v1/community/follows/$userBId")
                .header("Authorization", "Bearer $tokenA")
                .exchange()
                .expectStatus()
                .isNotFound
        }
    }

    @Nested
    @DisplayName("팔로우 상태 조회 GET /api/v1/community/follows/{userId}/status")
    inner class FollowStatus {
        @Test
        fun `should_getFollowStatus_when_authenticated`() {
            val (_, tokenA) = registerAndGetToken("statusA")
            val (userBId, _) = registerAndGetToken("statusB")

            // 팔로우 후 상태 조회
            client
                .post()
                .uri("/api/v1/community/follows/$userBId")
                .header("Authorization", "Bearer $tokenA")
                .exchange()
                .expectStatus()
                .isCreated

            client
                .get()
                .uri("/api/v1/community/follows/$userBId/status")
                .header("Authorization", "Bearer $tokenA")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.followerCount")
                .isEqualTo(1)
        }
    }

    @Nested
    @DisplayName("팔로잉 목록 GET /api/v1/community/follows/following")
    inner class FollowingList {
        @Test
        fun `should_getFollowingList_when_authenticated`() {
            val (_, tokenA) = registerAndGetToken("followingListA")
            val (userBId, _) = registerAndGetToken("followingListB")

            client
                .post()
                .uri("/api/v1/community/follows/$userBId")
                .header("Authorization", "Bearer $tokenA")
                .exchange()
                .expectStatus()
                .isCreated

            client
                .get()
                .uri("/api/v1/community/follows/following")
                .header("Authorization", "Bearer $tokenA")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.items")
                .isArray
                .jsonPath("$.data.totalElements")
                .isEqualTo(1)
        }
    }

    @Nested
    @DisplayName("팔로워 목록 GET /api/v1/community/follows/followers")
    inner class FollowersList {
        @Test
        fun `should_getFollowersList_when_authenticated`() {
            val (_, tokenA) = registerAndGetToken("followersListA")
            val (userBId, tokenB) = registerAndGetToken("followersListB")

            // A가 B를 팔로우 → B의 팔로워 목록에 A가 보여야 함
            client
                .post()
                .uri("/api/v1/community/follows/$userBId")
                .header("Authorization", "Bearer $tokenA")
                .exchange()
                .expectStatus()
                .isCreated

            client
                .get()
                .uri("/api/v1/community/follows/followers")
                .header("Authorization", "Bearer $tokenB")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.totalElements")
                .isEqualTo(1)
        }
    }

    @Nested
    @DisplayName("팔로우 피드 GET /api/v1/community/feed")
    inner class Feed {
        @Test
        fun `should_getFeed_when_authenticated`() {
            val (userAId, tokenA) = registerAndGetToken("feedA")
            val (userBId, _) = registerAndGetToken("feedB")

            // A가 B를 팔로우하고 B가 스킬 발행
            client
                .post()
                .uri("/api/v1/community/follows/$userBId")
                .header("Authorization", "Bearer $tokenA")
                .exchange()
                .expectStatus()
                .isCreated

            createPublishedSkill(userBId)

            client
                .get()
                .uri("/api/v1/community/feed")
                .header("Authorization", "Bearer $tokenA")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.items")
                .isArray
        }
    }

    // =========================================================================
    // 토론(Discussion) API
    // =========================================================================

    @Nested
    @DisplayName("질문 작성 POST /api/v1/community/skills/{skillId}/discussions")
    inner class CreateDiscussion {
        @Test
        fun `should_createDiscussion_when_authenticated`() {
            val (userAId, tokenA) = registerAndGetToken("discCreateA")
            val skillId = createPublishedSkill(userAId)

            client
                .post()
                .uri("/api/v1/community/skills/$skillId/discussions")
                .header("Authorization", "Bearer $tokenA")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "title" to "테스트 질문 제목",
                        "content" to "테스트 질문 내용입니다.",
                    ),
                ).exchange()
                .expectStatus()
                .isCreated
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.title")
                .isEqualTo("테스트 질문 제목")
                .jsonPath("$.data.depth")
                .isEqualTo(0)
        }

        @Test
        fun `should_failCreate_when_unauthenticated`() {
            val (userAId, _) = registerAndGetToken("discCreateAnon")
            val skillId = createPublishedSkill(userAId)

            client
                .post()
                .uri("/api/v1/community/skills/$skillId/discussions")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "title" to "비인증 질문",
                        "content" to "비인증 상태에서 작성 시도",
                    ),
                ).exchange()
                .expectStatus()
                .isUnauthorized
        }
    }

    @Nested
    @DisplayName("질문 목록 조회 GET /api/v1/community/skills/{skillId}/discussions")
    inner class GetDiscussions {
        @Test
        fun `should_getDiscussions_when_skillExists`() {
            val (userAId, tokenA) = registerAndGetToken("discListA")
            val skillId = createPublishedSkill(userAId)

            // 질문 2개 작성
            repeat(2) { i ->
                client
                    .post()
                    .uri("/api/v1/community/skills/$skillId/discussions")
                    .header("Authorization", "Bearer $tokenA")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(
                        mapOf(
                            "title" to "질문 $i",
                            "content" to "질문 내용 $i",
                        ),
                    ).exchange()
                    .expectStatus()
                    .isCreated
            }

            client
                .get()
                .uri("/api/v1/community/skills/$skillId/discussions")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.items")
                .isArray
                .jsonPath("$.data.totalElements")
                .isEqualTo(2)
        }
    }

    @Nested
    @DisplayName("질문 상세 조회 GET /api/v1/community/skills/{skillId}/discussions/{discussionId}")
    inner class GetDiscussionDetail {
        @Test
        fun `should_getDetail_when_discussionExists`() {
            val (userAId, tokenA) = registerAndGetToken("discDetailA")
            val skillId = createPublishedSkill(userAId)

            // 질문 작성
            val createResponse =
                client
                    .post()
                    .uri("/api/v1/community/skills/$skillId/discussions")
                    .header("Authorization", "Bearer $tokenA")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(
                        mapOf(
                            "title" to "상세 조회 질문",
                            "content" to "상세 조회 테스트 내용",
                        ),
                    ).exchange()
                    .expectStatus()
                    .isCreated
                    .returnResult(Map::class.java)
                    .responseBody
                    .blockFirst()

            @Suppress("UNCHECKED_CAST")
            val data = createResponse?.get("data") as? Map<*, *>
            val discussionId = data?.get("id")?.toString() ?: error("discussionId 없음")

            client
                .get()
                .uri("/api/v1/community/skills/$skillId/discussions/$discussionId")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.id")
                .isEqualTo(discussionId)
                .jsonPath("$.data.title")
                .isEqualTo("상세 조회 질문")
        }
    }

    @Nested
    @DisplayName("답변 작성 POST /api/v1/community/skills/{skillId}/discussions/{discussionId}/replies")
    inner class CreateReply {
        @Test
        fun `should_createReply_when_authenticated`() {
            val (userAId, tokenA) = registerAndGetToken("replyA")
            val skillId = createPublishedSkill(userAId)

            val questionId = createQuestion(skillId, tokenA, "답변 달릴 질문", "질문 내용")

            client
                .post()
                .uri("/api/v1/community/skills/$skillId/discussions/$questionId/replies")
                .header("Authorization", "Bearer $tokenA")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(mapOf("content" to "이것이 답변입니다."))
                .exchange()
                .expectStatus()
                .isCreated
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.depth")
                .isEqualTo(1)
                .jsonPath("$.data.content")
                .isEqualTo("이것이 답변입니다.")
        }
    }

    @Nested
    @DisplayName("디스커션 수정 PUT /api/v1/community/skills/{skillId}/discussions/{discussionId}")
    inner class UpdateDiscussion {
        @Test
        fun `should_update_when_owner`() {
            val (userAId, tokenA) = registerAndGetToken("updateA")
            val skillId = createPublishedSkill(userAId)
            val questionId = createQuestion(skillId, tokenA, "수정 전 제목", "수정 전 내용")

            client
                .put()
                .uri("/api/v1/community/skills/$skillId/discussions/$questionId")
                .header("Authorization", "Bearer $tokenA")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(mapOf("content" to "수정된 내용입니다."))
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.content")
                .isEqualTo("수정된 내용입니다.")
        }

        @Test
        fun `should_failUpdate_when_notOwner`() {
            val (userAId, tokenA) = registerAndGetToken("updateOwner")
            val (_, tokenB) = registerAndGetToken("updateOther")
            val skillId = createPublishedSkill(userAId)
            val questionId = createQuestion(skillId, tokenA, "타인 수정 시도", "원본 내용")

            client
                .put()
                .uri("/api/v1/community/skills/$skillId/discussions/$questionId")
                .header("Authorization", "Bearer $tokenB")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(mapOf("content" to "타인이 수정한 내용"))
                .exchange()
                .expectStatus()
                .isForbidden
        }
    }

    @Nested
    @DisplayName("디스커션 삭제 DELETE /api/v1/community/skills/{skillId}/discussions/{discussionId}")
    inner class DeleteDiscussion {
        @Test
        fun `should_delete_when_owner`() {
            val (userAId, tokenA) = registerAndGetToken("deleteA")
            val skillId = createPublishedSkill(userAId)
            val questionId = createQuestion(skillId, tokenA, "삭제될 질문", "삭제 테스트")

            client
                .delete()
                .uri("/api/v1/community/skills/$skillId/discussions/$questionId")
                .header("Authorization", "Bearer $tokenA")
                .exchange()
                .expectStatus()
                .isNoContent
        }
    }

    @Nested
    @DisplayName("답변 채택 POST /api/v1/community/skills/{skillId}/discussions/{discussionId}/accept")
    inner class AcceptAnswer {
        @Test
        fun `should_acceptAnswer_when_skillOwner`() {
            val (userAId, tokenA) = registerAndGetToken("acceptOwner")
            val skillId = createPublishedSkill(userAId)
            val questionId = createQuestion(skillId, tokenA, "채택 테스트 질문", "질문 내용")
            val replyId = createReply(skillId, questionId, tokenA, "채택될 답변")

            client
                .post()
                .uri("/api/v1/community/skills/$skillId/discussions/$replyId/accept")
                .header("Authorization", "Bearer $tokenA")
                .exchange()
                .expectStatus()
                .isNoContent
        }

        @Test
        fun `should_failAccept_when_notSkillOwner`() {
            val (userAId, tokenA) = registerAndGetToken("acceptNonOwner")
            val (_, tokenB) = registerAndGetToken("acceptNonOwnerB")
            val skillId = createPublishedSkill(userAId)
            val questionId = createQuestion(skillId, tokenA, "채택 권한 테스트", "질문 내용")
            val replyId = createReply(skillId, questionId, tokenA, "채택 시도될 답변")

            // 스킬 소유자가 아닌 B가 채택 시도 → 403
            client
                .post()
                .uri("/api/v1/community/skills/$skillId/discussions/$replyId/accept")
                .header("Authorization", "Bearer $tokenB")
                .exchange()
                .expectStatus()
                .isForbidden
        }
    }

    @Nested
    @DisplayName("답변 채택 해제 DELETE /api/v1/community/skills/{skillId}/discussions/{discussionId}/accept")
    inner class CancelAccept {
        @Test
        fun `should_cancelAccept_when_skillOwner`() {
            val (userAId, tokenA) = registerAndGetToken("cancelAcceptA")
            val skillId = createPublishedSkill(userAId)
            val questionId = createQuestion(skillId, tokenA, "채택 해제 테스트", "질문 내용")
            val replyId = createReply(skillId, questionId, tokenA, "채택 후 해제될 답변")

            // 채택
            client
                .post()
                .uri("/api/v1/community/skills/$skillId/discussions/$replyId/accept")
                .header("Authorization", "Bearer $tokenA")
                .exchange()
                .expectStatus()
                .isNoContent

            // 채택 해제
            client
                .delete()
                .uri("/api/v1/community/skills/$skillId/discussions/$replyId/accept")
                .header("Authorization", "Bearer $tokenA")
                .exchange()
                .expectStatus()
                .isNoContent
        }
    }

    // =========================================================================
    // 헬퍼 — 디스커션 생성
    // =========================================================================

    /**
     * 질문을 작성하고 discussionId(UUID 문자열)를 반환한다.
     */
    private fun createQuestion(
        skillId: UUID,
        token: String,
        title: String,
        content: String,
    ): String {
        val response =
            client
                .post()
                .uri("/api/v1/community/skills/$skillId/discussions")
                .header("Authorization", "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(mapOf("title" to title, "content" to content))
                .exchange()
                .expectStatus()
                .isCreated
                .returnResult(Map::class.java)
                .responseBody
                .blockFirst()

        @Suppress("UNCHECKED_CAST")
        val data = response?.get("data") as? Map<*, *>
        return data?.get("id")?.toString() ?: error("질문 작성 실패 — discussionId 없음")
    }

    /**
     * 답변을 작성하고 replyId(UUID 문자열)를 반환한다.
     */
    private fun createReply(
        skillId: UUID,
        questionId: String,
        token: String,
        content: String,
    ): String {
        val response =
            client
                .post()
                .uri("/api/v1/community/skills/$skillId/discussions/$questionId/replies")
                .header("Authorization", "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(mapOf("content" to content))
                .exchange()
                .expectStatus()
                .isCreated
                .returnResult(Map::class.java)
                .responseBody
                .blockFirst()

        @Suppress("UNCHECKED_CAST")
        val data = response?.get("data") as? Map<*, *>
        return data?.get("id")?.toString() ?: error("답변 작성 실패 — replyId 없음")
    }
}
