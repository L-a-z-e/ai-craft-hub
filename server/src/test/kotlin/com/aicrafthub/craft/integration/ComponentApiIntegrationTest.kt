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
 * 스킬 컴포넌트 HTTP API 통합 테스트.
 * WebTestClient로 실제 HTTP 요청을 보내 Security 필터 체인 포함 검증.
 */
@Suppress("NonAsciiCharacters")
@DisplayName("Component API 통합 테스트")
class ComponentApiIntegrationTest : IntegrationTestBase() {
    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var registerUseCase: RegisterUseCase

    @Autowired
    private lateinit var tokenProvider: com.aicrafthub.auth.application.port.outbound.session.TokenProvider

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

    // --- 헬퍼 ---

    private fun createTestUserAndToken(): Pair<UUID, String> {
        val suffix = System.nanoTime() % 1_000_000_000
        val result =
            registerUseCase.register(
                RegisterCommand(
                    email = "comp-$suffix@test.com",
                    password = "Test1234!",
                    nickname = "cp$suffix",
                ),
            )
        val userId = result.user.id.value
        val token = result.accessToken
        return Pair(userId, token)
    }

    private fun createTestSkill(authorId: UUID): UUID =
        createSkillUseCase
            .create(
                command =
                    CreateSkillCommand(
                        title = "컴포넌트 테스트 스킬 ${System.nanoTime()}",
                        description = "컴포넌트 API 통합 테스트용 스킬입니다.",
                        tags = listOf("test", "component"),
                        license = "FREE_OPEN",
                    ),
                authorId = authorId,
            ).id

    private fun addComponent(
        skillId: UUID,
        authorId: UUID,
    ): UUID =
        manageComponentUseCase
            .createComponent(
                command =
                    CreateComponentCommand(
                        skillId = skillId,
                        type = "PROMPT",
                        content = "당신은 코드 리뷰 전문가입니다. 제공된 코드를 분석하세요.",
                        orderIndex = 0,
                    ),
                authorId = authorId,
            ).id

    @Nested
    @DisplayName("컴포넌트 목록 조회")
    inner class GetComponents {
        @Test
        fun `should_getComponents_when_skillExists`() {
            val (userId, _) = createTestUserAndToken()
            val skillId = createTestSkill(userId)
            addComponent(skillId, userId)
            // getComponents 공개 API는 PUBLISHED 상태만 응답한다 — publish 필수
            publishSkillUseCase.publish(
                command = PublishSkillCommand(skillId = skillId),
                authorId = userId,
            )

            client
                .get()
                .uri("/api/v1/skills/$skillId/components")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data")
                .isArray
                .jsonPath("$.data[0].type")
                .isEqualTo("PROMPT")
        }
    }

    @Nested
    @DisplayName("컴포넌트 추가")
    inner class CreateComponent {
        @Test
        fun `should_addComponent_when_owner`() {
            val (userId, token) = createTestUserAndToken()
            val skillId = createTestSkill(userId)

            client
                .post()
                .uri("/api/v1/skills/$skillId/components")
                .header("Authorization", "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "type" to "PROMPT",
                        "content" to "당신은 전문 코드 리뷰어입니다. 코드를 분석하세요.",
                        "orderIndex" to 0,
                    ),
                ).exchange()
                .expectStatus()
                .isCreated
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.type")
                .isEqualTo("PROMPT")
                .jsonPath("$.data.orderIndex")
                .isEqualTo(0)
        }

        @Test
        fun `should_return401_when_unauthenticated`() {
            val (userId, _) = createTestUserAndToken()
            val skillId = createTestSkill(userId)

            client
                .post()
                .uri("/api/v1/skills/$skillId/components")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "type" to "PROMPT",
                        "content" to "내용",
                        "orderIndex" to 0,
                    ),
                ).exchange()
                .expectStatus()
                .isUnauthorized
        }
    }

    @Nested
    @DisplayName("컴포넌트 순서 변경")
    inner class ReorderComponents {
        @Test
        fun `should_reorderComponents_when_owner`() {
            val (userId, token) = createTestUserAndToken()
            val skillId = createTestSkill(userId)

            val firstId = addComponent(skillId, userId)
            val secondId =
                manageComponentUseCase
                    .createComponent(
                        command =
                            CreateComponentCommand(
                                skillId = skillId,
                                type = "CONTEXT",
                                content = "컨텍스트 내용입니다.",
                                orderIndex = 1,
                            ),
                        authorId = userId,
                    ).id

            // 순서를 역전시켜 재정렬
            client
                .patch()
                .uri("/api/v1/skills/$skillId/components/order")
                .header("Authorization", "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "componentIds" to listOf(secondId.toString(), firstId.toString()),
                    ),
                ).exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data")
                .isArray
                .jsonPath("$.data.length()")
                .isEqualTo(2)
        }

        @Test
        fun `should_return401_when_unauthenticated`() {
            val (userId, _) = createTestUserAndToken()
            val skillId = createTestSkill(userId)
            val componentId = addComponent(skillId, userId)

            client
                .patch()
                .uri("/api/v1/skills/$skillId/components/order")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "componentIds" to listOf(componentId.toString()),
                    ),
                ).exchange()
                .expectStatus()
                .isUnauthorized
        }
    }
}
