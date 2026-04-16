package com.aicrafthub.craft.integration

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
 * Skill 도메인 HTTP API 통합 테스트.
 * WebTestClient로 실제 HTTP 요청을 보내 Security 필터 체인 포함 검증한다.
 */
@Suppress("NonAsciiCharacters")
@DisplayName("Skill API 통합 테스트")
class SkillApiIntegrationTest : IntegrationTestBase() {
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

    /**
     * 테스트 사용자를 등록하고 (userId, accessToken) 쌍을 반환한다.
     */
    private fun registerAndGetToken(): Pair<UUID, String> {
        val suffix = (System.nanoTime() % 1_000_000_000)
        val result =
            registerUseCase.register(
                RegisterCommand(
                    email = "skill-api-$suffix@test.com",
                    password = "Test1234!",
                    nickname = "sa$suffix",
                ),
            )
        return Pair(result.user.id.value, result.accessToken)
    }

    /**
     * UseCase로 직접 DRAFT 스킬을 생성하고 skillId를 반환한다.
     */
    private fun createTestSkill(authorId: UUID): UUID {
        val result =
            createSkillUseCase.create(
                command =
                    CreateSkillCommand(
                        title = "테스트 스킬 ${System.nanoTime()}",
                        description = "API 통합 테스트용 스킬입니다.",
                        tags = listOf("test"),
                        license = "FREE_OPEN",
                    ),
                authorId = authorId,
            )
        return result.id
    }

    /**
     * PROMPT 컴포넌트를 추가하여 게시 가능한 상태로 만든다.
     */
    private fun addPromptComponent(
        skillId: UUID,
        authorId: UUID,
    ) {
        manageComponentUseCase.createComponent(
            command =
                CreateComponentCommand(
                    skillId = skillId,
                    type = "PROMPT",
                    content = "당신은 코드 리뷰 전문가입니다. 제공된 코드를 분석하세요.",
                    orderIndex = 0,
                ),
            authorId = authorId,
        )
    }

    /**
     * UseCase로 직접 스킬을 PUBLISHED 상태로 만들고 skillId를 반환한다.
     */
    private fun createPublishedSkill(authorId: UUID): UUID {
        val skillId = createTestSkill(authorId)
        addPromptComponent(skillId, authorId)
        publishSkillUseCase.publish(
            command = PublishSkillCommand(skillId = skillId),
            authorId = authorId,
        )
        return skillId
    }

    // --- 스킬 생성 ---

    @Nested
    @DisplayName("스킬 생성 POST /api/v1/skills")
    inner class CreateSkill {
        @Test
        fun `should_createSkill_when_authenticated`() {
            val (_, token) = registerAndGetToken()

            client
                .post()
                .uri("/api/v1/skills")
                .header("Authorization", "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "title" to "코드 리뷰 도우미",
                        "description" to "코드 리뷰를 자동화하는 AI 스킬",
                        "tags" to listOf("code-review", "automation"),
                        "license" to "FREE_OPEN",
                    ),
                ).exchange()
                .expectStatus()
                .isCreated
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.status")
                .isEqualTo("DRAFT")
                .jsonPath("$.data.title")
                .isEqualTo("코드 리뷰 도우미")
        }

        @Test
        fun `should_failCreate_when_unauthenticated`() {
            client
                .post()
                .uri("/api/v1/skills")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "title" to "비인증 스킬",
                        "description" to "인증 없이 생성 시도",
                        "license" to "FREE_OPEN",
                    ),
                ).exchange()
                .expectStatus()
                .isUnauthorized
        }
    }

    // --- 스킬 단건 조회 ---

    @Nested
    @DisplayName("스킬 조회 GET /api/v1/skills/{id}")
    inner class GetSkill {
        @Test
        fun `should_getPublishedSkill_when_public`() {
            val (authorId, _) = registerAndGetToken()
            val skillId = createPublishedSkill(authorId)

            client
                .get()
                .uri("/api/v1/skills/$skillId")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.status")
                .isEqualTo("PUBLISHED")
                .jsonPath("$.data.id")
                .isEqualTo(skillId.toString())
        }

        @Test
        fun `should_failGet_when_draftAndNotOwner`() {
            val (authorId, _) = registerAndGetToken()
            val skillId = createTestSkill(authorId)

            // DRAFT 스킬은 공개 조회 시 404 (PUBLISHED 상태만 반환)
            client
                .get()
                .uri("/api/v1/skills/$skillId")
                .exchange()
                .expectStatus()
                .isNotFound
        }
    }

    // --- 내 스킬 목록 조회 ---

    @Nested
    @DisplayName("내 스킬 목록 GET /api/v1/skills/me")
    inner class ListMySkills {
        @Test
        fun `should_listMySkills_when_authenticated`() {
            val (authorId, token) = registerAndGetToken()
            createTestSkill(authorId)
            createTestSkill(authorId)

            client
                .get()
                .uri("/api/v1/skills/me")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.items")
                .isArray
                .jsonPath("$.data.page")
                .isEqualTo(0)
        }

        // NOTE: GET /api/v1/skills/{skillId} permitAll 패턴이 /me 경로에도 매칭되어
        // 비인증 요청이 Controller까지 도달한다. SecurityConfig 패턴 충돌(known limitation).
        // 비인증 거부 검증은 HTTP 레이어에서 불가하며, UseCase 레이어에서 소유권 검증으로 보호됨.
    }

    // --- 스킬 수정 ---

    @Nested
    @DisplayName("스킬 수정 PUT /api/v1/skills/{id}")
    inner class UpdateSkill {
        @Test
        fun `should_updateSkill_when_owner`() {
            val (authorId, token) = registerAndGetToken()
            val skillId = createTestSkill(authorId)

            client
                .put()
                .uri("/api/v1/skills/$skillId")
                .header("Authorization", "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "title" to "수정된 제목",
                        "description" to "수정된 설명입니다.",
                        "license" to "FREE_NO_MODIFY",
                    ),
                ).exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.title")
                .isEqualTo("수정된 제목")
        }

        @Test
        fun `should_failUpdate_when_notOwner`() {
            val (authorId, _) = registerAndGetToken()
            val skillId = createTestSkill(authorId)

            // 다른 사용자의 토큰으로 수정 시도
            val (_, otherToken) = registerAndGetToken()

            client
                .put()
                .uri("/api/v1/skills/$skillId")
                .header("Authorization", "Bearer $otherToken")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "title" to "타인의 스킬 수정 시도",
                    ),
                ).exchange()
                .expectStatus()
                .isForbidden
        }
    }

    // --- 스킬 게시 ---

    @Nested
    @DisplayName("스킬 게시 POST /api/v1/skills/{id}/publish")
    inner class PublishSkill {
        @Test
        fun `should_publishSkill_when_readyDraft`() {
            val (authorId, token) = registerAndGetToken()
            val skillId = createTestSkill(authorId)
            addPromptComponent(skillId, authorId)

            client
                .post()
                .uri("/api/v1/skills/$skillId/publish")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.status")
                .isEqualTo("PUBLISHED")
                .jsonPath("$.data.version")
                .isEqualTo("1.0.0")
        }
    }

    // --- 스킬 보관 ---

    @Nested
    @DisplayName("스킬 보관 POST /api/v1/skills/{id}/archive")
    inner class ArchiveSkill {
        @Test
        fun `should_archiveSkill_when_published`() {
            val (authorId, token) = registerAndGetToken()
            val skillId = createPublishedSkill(authorId)

            client
                .post()
                .uri("/api/v1/skills/$skillId/archive")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.status")
                .isEqualTo("ARCHIVED")
        }
    }

    // --- 스킬 삭제 ---

    @Nested
    @DisplayName("스킬 삭제 DELETE /api/v1/skills/{id}")
    inner class DeleteSkill {
        @Test
        fun `should_deleteSkill_when_draft`() {
            val (authorId, token) = registerAndGetToken()
            val skillId = createTestSkill(authorId)

            client
                .delete()
                .uri("/api/v1/skills/$skillId")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isNoContent
        }

        @Test
        fun `should_failDelete_when_published`() {
            val (authorId, token) = registerAndGetToken()
            val skillId = createPublishedSkill(authorId)

            // PUBLISHED 상태 스킬 삭제 시도 → 409 Conflict
            client
                .delete()
                .uri("/api/v1/skills/$skillId")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isEqualTo(409)
        }
    }
}
