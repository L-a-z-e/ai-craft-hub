package com.aicrafthub.common.integration

import com.aicrafthub.auth.application.dto.shared.RegisterCommand
import com.aicrafthub.auth.application.port.inbound.user.RegisterUseCase
import com.aicrafthub.auth.application.port.outbound.session.TokenProvider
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
 * Security 경계 통합 테스트.
 * 인증/인가 필터 체인이 올바르게 동작하는지 실제 HTTP 요청으로 검증한다.
 */
@Suppress("NonAsciiCharacters")
@DisplayName("Security 경계 통합 테스트")
class SecurityBoundaryTest : IntegrationTestBase() {
    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var registerUseCase: RegisterUseCase

    @Autowired
    private lateinit var tokenProvider: TokenProvider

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
        val suffix = System.nanoTime() % 1_000_000_000
        val result =
            registerUseCase.register(
                RegisterCommand(
                    email = "sec-$suffix@test.com",
                    password = "Test1234!",
                    nickname = "sec$suffix",
                ),
            )
        return Pair(result.user.id.value, result.accessToken)
    }

    private fun createDraftSkill(authorId: UUID): UUID {
        val result =
            createSkillUseCase.create(
                command =
                    CreateSkillCommand(
                        title = "보안테스트 스킬 ${System.nanoTime()}",
                        description = "Security 통합 테스트용 스킬",
                        tags = listOf("security"),
                        license = "FREE_OPEN",
                    ),
                authorId = authorId,
            )
        return result.id
    }

    private fun createPublishedSkill(authorId: UUID): UUID {
        val skillId = createDraftSkill(authorId)
        manageComponentUseCase.createComponent(
            command =
                CreateComponentCommand(
                    skillId = skillId,
                    type = "PROMPT",
                    content = "보안 테스트를 위한 프롬프트 컴포넌트입니다.",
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

    // --- 인증 경계 ---

    @Nested
    @DisplayName("토큰 없이 인증 필요 엔드포인트 접근")
    inner class NoToken {
        @Test
        fun `should_return401_when_accessProtectedEndpointWithoutToken`() {
            // POST /api/v1/skills 는 인증 필요 엔드포인트
            client
                .post()
                .uri("/api/v1/skills")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "title" to "인증 없이 생성 시도",
                        "description" to "토큰 없는 요청",
                        "license" to "FREE_OPEN",
                    ),
                ).exchange()
                .expectStatus()
                .isUnauthorized
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(false)
                .jsonPath("$.error.code")
                .isEqualTo("AU-0001")
        }
    }

    @Nested
    @DisplayName("잘못된 JWT로 접근")
    inner class InvalidJwt {
        @Test
        fun `should_return401WithJson_when_accessWithMalformedJwt`() {
            // 조작된 토큰: 구조는 JWT처럼 보이지만 서명이 올바르지 않다
            val malformedToken = "eyJhbGciOiJIUzI1NiJ9.eyJzdWIiOiJmYWtlIn0.INVALID_SIGNATURE"

            client
                .post()
                .uri("/api/v1/skills")
                .header("Authorization", "Bearer $malformedToken")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "title" to "조작된 토큰 테스트",
                        "description" to "잘못된 JWT 서명",
                        "license" to "FREE_OPEN",
                    ),
                ).exchange()
                .expectStatus()
                .isUnauthorized
                .expectHeader()
                .valueEquals("Content-Type", "application/json;charset=UTF-8")
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(false)
                .jsonPath("$.error.code")
                .isEqualTo("AU-0001")
        }
    }

    @Nested
    @DisplayName("다른 유저 리소스 수정 시도")
    inner class OtherUserResource {
        @Test
        fun `should_return403_when_modifyOtherUserSkill`() {
            val (authorId, _) = registerAndGetToken()
            val skillId = createDraftSkill(authorId)

            // 다른 사용자의 토큰으로 수정 시도
            val (_, otherToken) = registerAndGetToken()

            client
                .put()
                .uri("/api/v1/skills/$skillId")
                .header("Authorization", "Bearer $otherToken")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "title" to "다른 유저가 수정 시도",
                        "description" to "IDOR 공격 시나리오",
                        "license" to "FREE_OPEN",
                    ),
                ).exchange()
                .expectStatus()
                .isForbidden
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(false)
        }
    }

    @Nested
    @DisplayName("permitAll 엔드포인트 접근")
    inner class PermitAll {
        @Test
        fun `should_return200_when_accessPermitAllEndpoint`() {
            // GET /api/v1/categories 는 permitAll
            client
                .get()
                .uri("/api/v1/categories")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
        }
    }

    @Nested
    @DisplayName("DRAFT 스킬 비소유자 접근")
    inner class DraftSkillAccess {
        @Test
        fun `should_return404_when_nonOwnerAccessesDraftSkill`() {
            val (authorId, _) = registerAndGetToken()
            val draftSkillId = createDraftSkill(authorId)

            // 비소유자(토큰 없음)가 DRAFT 스킬 조회 → 404 (PUBLISHED 상태만 공개)
            client
                .get()
                .uri("/api/v1/skills/$draftSkillId")
                .exchange()
                .expectStatus()
                .isNotFound

            // 다른 인증 사용자도 DRAFT 스킬 조회 불가 → 404
            val (_, otherToken) = registerAndGetToken()
            client
                .get()
                .uri("/api/v1/skills/$draftSkillId")
                .header("Authorization", "Bearer $otherToken")
                .exchange()
                .expectStatus()
                .isNotFound
        }
    }
}
