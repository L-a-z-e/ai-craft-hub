package com.aicrafthub.lab.integration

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
 * Lab 도메인 HTTP API 통합 테스트.
 * AI 외부 서비스(AICompositionAdapter, WatermarkAdapter)는 CircuitBreaker fallback 으로 격리된다.
 * Composition analyze 호출 시 ai-service 미응답 → fallback(synergyScore=0.5) 반환을 검증한다.
 */
@Suppress("NonAsciiCharacters")
@DisplayName("Lab API 통합 테스트")
class LabApiIntegrationTest : IntegrationTestBase() {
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

    private fun registerAndGetToken(): Pair<UUID, String> {
        val suffix = (System.nanoTime() % 1_000_000_000)
        val result =
            registerUseCase.register(
                RegisterCommand(
                    email = "lab-api-$suffix@test.com",
                    password = "Test1234!",
                    nickname = "lab$suffix",
                ),
            )
        return Pair(result.user.id.value, result.accessToken)
    }

    private fun createPublishedSkill(authorId: UUID): UUID {
        val skill =
            createSkillUseCase.create(
                command =
                    CreateSkillCommand(
                        title = "Lab 테스트 스킬 ${System.nanoTime()}",
                        description = "통합 테스트용 스킬",
                        tags = listOf("lab", "test"),
                        license = "FREE_OPEN",
                    ),
                authorId = authorId,
            )
        manageComponentUseCase.createComponent(
            command =
                CreateComponentCommand(
                    skillId = skill.id,
                    type = "PROMPT",
                    content = "Lab 테스트용 프롬프트 내용입니다.",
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

    private fun createDraftHarnessViaApi(token: String): UUID {
        val response =
            client
                .post()
                .uri("/api/v1/lab/harnesses")
                .header("Authorization", "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(mapOf("name" to "자동 생성 Harness ${System.nanoTime()}"))
                .exchange()
                .expectStatus()
                .isCreated
                .expectBody()
                .returnResult()
        val body = String(response.responseBody ?: byteArrayOf())
        val idPattern = Regex("\"id\":\"([^\"]+)\"")
        val match = idPattern.find(body) ?: error("Harness ID를 응답에서 찾을 수 없음: $body")
        return UUID.fromString(match.groupValues[1])
    }

    private fun createPublishedHarnessViaApi(
        token: String,
        userId: UUID,
    ): UUID {
        val harnessId = createDraftHarnessViaApi(token)
        val skillId = createPublishedSkill(userId)
        addSkillToHarnessViaApi(token, harnessId, skillId)
        client
            .post()
            .uri("/api/v1/lab/harnesses/$harnessId/publish")
            .header("Authorization", "Bearer $token")
            .exchange()
            .expectStatus()
            .isOk
        return harnessId
    }

    private fun addSkillToHarnessViaApi(
        token: String,
        harnessId: UUID,
        skillId: UUID,
    ) {
        client
            .post()
            .uri("/api/v1/lab/harnesses/$harnessId/skills")
            .header("Authorization", "Bearer $token")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(
                mapOf(
                    "skillId" to skillId.toString(),
                    "orderIndex" to 0,
                    "configuration" to emptyMap<String, Any>(),
                ),
            ).exchange()
            .expectStatus()
            .isOk
    }

    private fun createDraftExperimentViaApi(
        token: String,
        userId: UUID,
    ): UUID {
        val skillAId = createPublishedSkill(userId)
        val skillBId = createPublishedSkill(userId)
        val response =
            client
                .post()
                .uri("/api/v1/lab/experiments")
                .header("Authorization", "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "name" to "자동 생성 실험 ${System.nanoTime()}",
                        "variantASkillId" to skillAId.toString(),
                        "variantBSkillId" to skillBId.toString(),
                        "trafficPercentageA" to 50,
                    ),
                ).exchange()
                .expectStatus()
                .isCreated
                .expectBody()
                .returnResult()
        val body = String(response.responseBody ?: byteArrayOf())
        val idPattern = Regex("\"id\":\"([^\"]+)\"")
        val match = idPattern.find(body) ?: error("Experiment ID를 응답에서 찾을 수 없음: $body")
        return UUID.fromString(match.groupValues[1])
    }

    // ============================================================
    // Harness API
    // ============================================================

    @Nested
    @DisplayName("Harness 생성 POST /api/v1/lab/harnesses")
    inner class CreateHarness {
        @Test
        fun `should_createHarness_when_authenticated`() {
            val (_, token) = registerAndGetToken()

            client
                .post()
                .uri("/api/v1/lab/harnesses")
                .header("Authorization", "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(mapOf("name" to "AI 글쓰기 워크플로우", "description" to "테스트 설명"))
                .exchange()
                .expectStatus()
                .isCreated
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.status")
                .isEqualTo("DRAFT")
                .jsonPath("$.data.name")
                .isEqualTo("AI 글쓰기 워크플로우")
        }

        @Test
        fun `should_failCreate_when_unauthenticated`() {
            client
                .post()
                .uri("/api/v1/lab/harnesses")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(mapOf("name" to "비인증 Harness"))
                .exchange()
                .expectStatus()
                .isUnauthorized
        }
    }

    @Nested
    @DisplayName("Harness 수정 PUT /api/v1/lab/harnesses/{id}")
    inner class UpdateHarness {
        @Test
        fun `should_updateHarness_when_owner`() {
            val (_, token) = registerAndGetToken()
            val harnessId = createDraftHarnessViaApi(token)

            client
                .put()
                .uri("/api/v1/lab/harnesses/$harnessId")
                .header("Authorization", "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(mapOf("name" to "수정된 Harness 이름"))
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.data.name")
                .isEqualTo("수정된 Harness 이름")
        }

        @Test
        fun `should_failUpdate_when_notOwner`() {
            val (_, ownerToken) = registerAndGetToken()
            val (_, otherToken) = registerAndGetToken()
            val harnessId = createDraftHarnessViaApi(ownerToken)

            client
                .put()
                .uri("/api/v1/lab/harnesses/$harnessId")
                .header("Authorization", "Bearer $otherToken")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(mapOf("name" to "타인의 수정 시도"))
                .exchange()
                .expectStatus()
                .isForbidden
        }
    }

    @Nested
    @DisplayName("Harness 발행 POST /api/v1/lab/harnesses/{id}/publish")
    inner class PublishHarness {
        @Test
        fun `should_publishHarness_when_draftWithSkill`() {
            val (userId, token) = registerAndGetToken()
            val harnessId = createDraftHarnessViaApi(token)
            val skillId = createPublishedSkill(userId)
            addSkillToHarnessViaApi(token, harnessId, skillId)

            client
                .post()
                .uri("/api/v1/lab/harnesses/$harnessId/publish")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.data.status")
                .isEqualTo("PUBLISHED")
        }

        @Test
        fun `should_failPublish_when_noSkills`() {
            val (_, token) = registerAndGetToken()
            val harnessId = createDraftHarnessViaApi(token)

            client
                .post()
                .uri("/api/v1/lab/harnesses/$harnessId/publish")
                .header("Authorization", "Bearer $token")
                .exchange()
                // PUBLISH_REQUIREMENT_NOT_MET: 422
                .expectStatus()
                .isEqualTo(422)
        }
    }

    @Nested
    @DisplayName("Harness 보관 POST /api/v1/lab/harnesses/{id}/archive")
    inner class ArchiveHarness {
        @Test
        fun `should_archiveHarness_when_published`() {
            val (userId, token) = registerAndGetToken()
            val harnessId = createPublishedHarnessViaApi(token, userId)

            client
                .post()
                .uri("/api/v1/lab/harnesses/$harnessId/archive")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isNoContent
        }
    }

    @Nested
    @DisplayName("Harness 삭제 DELETE /api/v1/lab/harnesses/{id}")
    inner class DeleteHarness {
        @Test
        fun `should_deleteHarness_when_draft`() {
            val (_, token) = registerAndGetToken()
            val harnessId = createDraftHarnessViaApi(token)

            client
                .delete()
                .uri("/api/v1/lab/harnesses/$harnessId")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isNoContent
        }

        @Test
        fun `should_failDelete_when_published`() {
            val (userId, token) = registerAndGetToken()
            val harnessId = createPublishedHarnessViaApi(token, userId)

            client
                .delete()
                .uri("/api/v1/lab/harnesses/$harnessId")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isEqualTo(409)
        }
    }

    @Nested
    @DisplayName("공개 Harness 목록 GET /api/v1/lab/harnesses")
    inner class ListPublicHarnesses {
        @Test
        fun `should_returnOnlyPublishedHarnesses_when_public`() {
            val (userId, token) = registerAndGetToken()
            createPublishedHarnessViaApi(token, userId)

            client
                .get()
                .uri("/api/v1/lab/harnesses")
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

    @Nested
    @DisplayName("내 Harness 목록 GET /api/v1/lab/harnesses/mine")
    inner class ListMyHarnesses {
        @Test
        fun `should_returnAllStatuses_when_owner`() {
            val (_, token) = registerAndGetToken()
            createDraftHarnessViaApi(token)

            client
                .get()
                .uri("/api/v1/lab/harnesses/mine")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.data.items")
                .isArray
        }
    }

    @Nested
    @DisplayName("Harness 상세 GET /api/v1/lab/harnesses/{id}")
    inner class GetHarnessDetail {
        @Test
        fun `should_failGetDetail_when_guestQueriesDraft`() {
            val (_, ownerToken) = registerAndGetToken()
            val harnessId = createDraftHarnessViaApi(ownerToken)

            // 비인증 사용자가 DRAFT harness 조회 → 404
            client
                .get()
                .uri("/api/v1/lab/harnesses/$harnessId")
                .exchange()
                .expectStatus()
                .isNotFound
        }
    }

    // ============================================================
    // Experiment API
    // ============================================================

    @Nested
    @DisplayName("실험 생성 POST /api/v1/lab/experiments")
    inner class CreateExperiment {
        @Test
        fun `should_createExperiment_when_twoDistinctPublishedSkills`() {
            val (userId, token) = registerAndGetToken()
            val skillAId = createPublishedSkill(userId)
            val skillBId = createPublishedSkill(userId)

            client
                .post()
                .uri("/api/v1/lab/experiments")
                .header("Authorization", "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "name" to "A/B 테스트 실험",
                        "variantASkillId" to skillAId.toString(),
                        "variantBSkillId" to skillBId.toString(),
                        "trafficPercentageA" to 50,
                    ),
                ).exchange()
                .expectStatus()
                .isCreated
                .expectBody()
                .jsonPath("$.data.status")
                .isEqualTo("DRAFT")
                .jsonPath("$.data.variants.length()")
                .isEqualTo(2)
        }

        @Test
        fun `should_failCreate_when_sameSkillForBothVariants`() {
            val (userId, token) = registerAndGetToken()
            val skillId = createPublishedSkill(userId)

            client
                .post()
                .uri("/api/v1/lab/experiments")
                .header("Authorization", "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "name" to "동일 스킬 실험",
                        "variantASkillId" to skillId.toString(),
                        "variantBSkillId" to skillId.toString(),
                        "trafficPercentageA" to 50,
                    ),
                ).exchange()
                .expectStatus()
                .isBadRequest
        }
    }

    @Nested
    @DisplayName("실험 시작/취소 POST /api/v1/lab/experiments/{id}/start|cancel")
    inner class StartCancelExperiment {
        @Test
        fun `should_startExperiment_when_draft`() {
            val (userId, token) = registerAndGetToken()
            val experimentId = createDraftExperimentViaApi(token, userId)

            client
                .post()
                .uri("/api/v1/lab/experiments/$experimentId/start")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.data.status")
                .isEqualTo("RUNNING")
        }

        @Test
        fun `should_cancelExperiment_when_running`() {
            val (userId, token) = registerAndGetToken()
            val experimentId = createDraftExperimentViaApi(token, userId)
            // 실험 시작
            client
                .post()
                .uri("/api/v1/lab/experiments/$experimentId/start")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isOk

            client
                .post()
                .uri("/api/v1/lab/experiments/$experimentId/cancel")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.data.status")
                .isEqualTo("CANCELLED")
        }
    }

    @Nested
    @DisplayName("내 실험 목록 GET /api/v1/lab/experiments/mine")
    inner class ListMyExperiments {
        @Test
        fun `should_listMyExperiments_when_authenticated`() {
            val (userId, token) = registerAndGetToken()
            createDraftExperimentViaApi(token, userId)

            client
                .get()
                .uri("/api/v1/lab/experiments/mine")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.data.items")
                .isArray
        }
    }

    @Nested
    @DisplayName("실험 권한 거부")
    inner class ExperimentPermission {
        @Test
        fun `should_failGetExperiment_when_notOwner`() {
            val (userId, ownerToken) = registerAndGetToken()
            val (_, otherToken) = registerAndGetToken()
            val experimentId = createDraftExperimentViaApi(ownerToken, userId)

            client
                .get()
                .uri("/api/v1/lab/experiments/$experimentId")
                .header("Authorization", "Bearer $otherToken")
                .exchange()
                .expectStatus()
                .isForbidden
        }
    }

    // ============================================================
    // Composition API
    // ============================================================

    @Nested
    @DisplayName("스킬 조합 분석 POST /api/v1/lab/composition/analyze")
    inner class AnalyzeComposition {
        /**
         * ai-service 미연결 시 CircuitBreaker fallback(synergyScore=0.5)이 반환된다.
         * 실제 API가 200 OK를 반환하고 응답 구조가 올바른지 검증한다.
         */
        @Test
        fun `should_returnFallbackResult_when_twoPublishedSkillsAndAiServiceUnavailable`() {
            val (userId, token) = registerAndGetToken()
            val skillAId = createPublishedSkill(userId)
            val skillBId = createPublishedSkill(userId)

            client
                .post()
                .uri("/api/v1/lab/composition/analyze")
                .header("Authorization", "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(mapOf("skillIds" to listOf(skillAId.toString(), skillBId.toString())))
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.synergyScore")
                .isEqualTo(0.5)
        }

        @Test
        fun `should_failAnalyze_when_onlyOneSkill`() {
            val (userId, token) = registerAndGetToken()
            val skillId = createPublishedSkill(userId)

            client
                .post()
                .uri("/api/v1/lab/composition/analyze")
                .header("Authorization", "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                // @field:Size(min=2) validation → 400 Bad Request
                .bodyValue(mapOf("skillIds" to listOf(skillId.toString())))
                .exchange()
                .expectStatus()
                .isBadRequest
        }

        @Test
        fun `should_failAnalyze_when_unauthenticated`() {
            client
                .post()
                .uri("/api/v1/lab/composition/analyze")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "skillIds" to listOf(UUID.randomUUID().toString(), UUID.randomUUID().toString()),
                    ),
                ).exchange()
                .expectStatus()
                .isUnauthorized
        }
    }
}
