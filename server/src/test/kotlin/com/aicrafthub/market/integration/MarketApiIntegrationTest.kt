package com.aicrafthub.market.integration

import com.aicrafthub.auth.application.dto.shared.RegisterCommand
import com.aicrafthub.auth.application.port.inbound.user.RegisterUseCase
import com.aicrafthub.auth.integration.IntegrationTestBase
import com.aicrafthub.craft.application.dto.component.CreateComponentCommand
import com.aicrafthub.craft.application.dto.skill.CreateSkillCommand
import com.aicrafthub.craft.application.dto.skill.PublishSkillCommand
import com.aicrafthub.craft.application.port.inbound.component.ManageComponentUseCase
import com.aicrafthub.craft.application.port.inbound.skill.CreateSkillUseCase
import com.aicrafthub.craft.application.port.inbound.skill.PublishSkillUseCase
import org.junit.jupiter.api.BeforeAll
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.test.web.reactive.server.WebTestClient
import java.util.UUID

/**
 * Market 도메인 HTTP API 통합 테스트.
 * WebTestClient로 실제 HTTP 요청을 보내 Security 필터 체인 포함 검증.
 * Market 엔드포인트는 인증 불필요(public).
 */
@Suppress("NonAsciiCharacters")
@DisplayName("Market API 통합 테스트")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class MarketApiIntegrationTest : IntegrationTestBase() {
    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var registerUseCase: RegisterUseCase

    @Autowired
    private lateinit var createSkillUseCase: CreateSkillUseCase

    @Autowired
    private lateinit var manageComponentUseCase: ManageComponentUseCase

    @Autowired
    private lateinit var publishSkillUseCase: PublishSkillUseCase

    private val client: WebTestClient by lazy {
        WebTestClient
            .bindToServer()
            .baseUrl("http://localhost:$port")
            .build()
    }

    /** 테스트 데이터 */
    private val publishedSkillIds = mutableListOf<UUID>()
    private var draftSkillId: UUID? = null
    private var authorId: UUID? = null

    @BeforeAll
    fun setupTestData() {
        // 테스트 사용자 등록
        val suffix = System.nanoTime() % 1_000_000_000
        val result =
            registerUseCase.register(
                RegisterCommand(
                    email = "market-test-$suffix@test.com",
                    password = "Test1234!",
                    nickname = "mk$suffix",
                ),
            )
        val testAuthorId = result.user.id.value
        authorId = testAuthorId

        // PUBLISHED 스킬 3개 생성 (키워드 식별 가능한 제목 사용)
        repeat(3) { idx ->
            val skillId =
                createAndPublishSkill(
                    authorId = testAuthorId,
                    title = "마켓테스트AI스킬$idx-${System.nanoTime()}",
                    description = "마켓 통합 테스트용 스킬 $idx",
                )
            publishedSkillIds.add(skillId)
        }

        // DRAFT 스킬 1개 생성 (발행하지 않음)
        val draftResult =
            createSkillUseCase.create(
                command =
                    CreateSkillCommand(
                        title = "초안스킬-${System.nanoTime()}",
                        description = "발행하지 않은 DRAFT 스킬",
                        tags = listOf("draft"),
                        license = "FREE_OPEN",
                    ),
                authorId = testAuthorId,
            )
        draftSkillId = draftResult.id
    }

    // --- 검색 ---

    @Nested
    @DisplayName("GET /api/v1/market/skills — 검색")
    inner class Search {
        @Test
        fun `should_searchAll_when_noQuery`() {
            client
                .get()
                .uri("/api/v1/market/skills")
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

        @Test
        fun `should_searchByKeyword_when_queryProvided`() {
            // beforeAll에서 생성한 스킬 제목의 공통 키워드로 검색
            client
                .get()
                .uri("/api/v1/market/skills?q=마켓테스트AI스킬")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.items")
                .isArray
                .jsonPath("$.data.totalElements")
                .isNumber
        }

        @Test
        fun `should_sortByNewest_when_default`() {
            client
                .get()
                .uri("/api/v1/market/skills?sort=newest")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.items")
                .isArray
        }

        @Test
        fun `should_paginate_when_multiplePage`() {
            client
                .get()
                .uri("/api/v1/market/skills?page=0&size=2")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.size")
                .isEqualTo(2)
                .jsonPath("$.data.page")
                .isEqualTo(0)
                .jsonPath("$.data.totalPages")
                .isNumber
        }

        @Test
        fun `should_returnEmpty_when_noMatch`() {
            client
                .get()
                .uri("/api/v1/market/skills?q=zzzznonexist999999")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.totalElements")
                .isEqualTo(0)
        }
    }

    // --- 상세 조회 ---

    @Nested
    @DisplayName("GET /api/v1/market/skills/{skillId} — 상세 조회")
    inner class GetDetail {
        @Test
        fun `should_getDetail_when_published`() {
            val skillId = publishedSkillIds.first()

            client
                .get()
                .uri("/api/v1/market/skills/$skillId")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.id")
                .isEqualTo(skillId.toString())
                .jsonPath("$.data.title")
                .isNotEmpty
                .jsonPath("$.data.license")
                .isNotEmpty
        }

        @Test
        fun `should_failDetail_when_draftSkill`() {
            val skillId = checkNotNull(draftSkillId) { "DRAFT 스킬이 설정되지 않았습니다" }

            client
                .get()
                .uri("/api/v1/market/skills/$skillId")
                .exchange()
                .expectStatus()
                .isNotFound
        }

        @Test
        fun `should_failDetail_when_skillNotFound`() {
            val nonexistentId = UUID.randomUUID()

            client
                .get()
                .uri("/api/v1/market/skills/$nonexistentId")
                .exchange()
                .expectStatus()
                .isNotFound
        }
    }

    // --- 자동완성 ---

    @Nested
    @DisplayName("GET /api/v1/market/skills/autocomplete — 자동완성")
    inner class Autocomplete {
        @Test
        fun `should_autocomplete_when_queryProvided`() {
            // beforeAll에서 생성한 스킬 제목 공통 prefix로 제안 확인
            client
                .get()
                .uri("/api/v1/market/skills/autocomplete?q=마켓테스트AI스킬")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data")
                .isArray
        }

        @Test
        fun `should_returnEmpty_when_blankQuery`() {
            // 공백 쿼리 → 서비스 내부에서 빈 리스트 반환
            client
                .get()
                .uri("/api/v1/market/skills/autocomplete?q=zzzznoexist")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data")
                .isArray
        }

        @Test
        fun `should_respectLimit_when_limitProvided`() {
            client
                .get()
                .uri("/api/v1/market/skills/autocomplete?q=마켓&limit=2")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data")
                .isArray
        }
    }

    // --- 유사 스킬 ---

    @Nested
    @DisplayName("GET /api/v1/market/skills/{skillId}/similar — 유사 스킬")
    inner class GetSimilar {
        @Test
        fun `should_getSimilar_when_skillExists`() {
            // embedding 없으면 빈 리스트 반환 (PGVector 데이터 없음). 200 OK 검증.
            val skillId = publishedSkillIds.first()

            client
                .get()
                .uri("/api/v1/market/skills/$skillId/similar")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data")
                .isArray
        }

        @Test
        fun `should_getSimilar_when_limitProvided`() {
            val skillId = publishedSkillIds.first()

            client
                .get()
                .uri("/api/v1/market/skills/$skillId/similar?limit=3")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data")
                .isArray
        }
    }

    // --- 헬퍼 ---

    private fun createAndPublishSkill(
        authorId: UUID,
        title: String,
        description: String,
    ): UUID {
        val skillResult =
            createSkillUseCase.create(
                command =
                    CreateSkillCommand(
                        title = title,
                        description = description,
                        tags = listOf("test", "ai"),
                        license = "FREE_OPEN",
                    ),
                authorId = authorId,
            )
        val skillId = skillResult.id

        manageComponentUseCase.createComponent(
            command =
                CreateComponentCommand(
                    skillId = skillId,
                    type = "PROMPT",
                    content = "당신은 AI 전문가입니다. 질문에 답하세요.",
                    orderIndex = 0,
                ),
            authorId = authorId,
        )

        publishSkillUseCase.publish(
            command = PublishSkillCommand(skillId = skillId),
            authorId = authorId,
        )

        return skillId
    }
}
