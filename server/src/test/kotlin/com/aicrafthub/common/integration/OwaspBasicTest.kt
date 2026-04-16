package com.aicrafthub.common.integration

import com.aicrafthub.auth.application.dto.shared.RegisterCommand
import com.aicrafthub.auth.application.port.inbound.user.RegisterUseCase
import com.aicrafthub.auth.integration.IntegrationTestBase
import com.aicrafthub.craft.application.dto.skill.CreateSkillCommand
import com.aicrafthub.craft.application.port.inbound.skill.CreateSkillUseCase
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient
import java.util.UUID

/**
 * OWASP Top 10 기반 기본 보안 점검 통합 테스트.
 * 실제 HTTP 요청으로 injection, IDOR, 입력 검증을 검증한다.
 */
@Suppress("NonAsciiCharacters")
@DisplayName("OWASP 기본 보안 통합 테스트")
class OwaspBasicTest : IntegrationTestBase() {
    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var registerUseCase: RegisterUseCase

    @Autowired
    private lateinit var createSkillUseCase: CreateSkillUseCase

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
                    email = "owasp-$suffix@test.com",
                    password = "Test1234!",
                    nickname = "ow$suffix",
                ),
            )
        return Pair(result.user.id.value, result.accessToken)
    }

    private fun createDraftSkill(authorId: UUID): UUID {
        val result =
            createSkillUseCase.create(
                command =
                    CreateSkillCommand(
                        title = "OWASP 테스트 스킬 ${System.nanoTime()}",
                        description = "OWASP 통합 테스트용 스킬입니다.",
                        tags = listOf("owasp"),
                        license = "FREE_OPEN",
                    ),
                authorId = authorId,
            )
        return result.id
    }

    // --- SQL Injection ---

    @Nested
    @DisplayName("A03: SQL Injection 시도")
    inner class SqlInjection {
        @Test
        fun `should_returnNormalResponse_when_sqlInjectionAttemptInSearch`() {
            // SQL Injection 페이로드를 검색 쿼리 파라미터로 전달한다.
            // 서버는 안전하게 처리(JPA 파라미터 바인딩)하여 정상 응답 또는 빈 목록을 반환해야 한다.
            client
                .get()
                .uri { builder ->
                    builder
                        .path("/api/v1/market/skills")
                        .queryParam("keyword", "' OR '1'='1'; DROP TABLE skills; --")
                        .build()
                }.exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                // 결과가 배열이면 injection이 특별한 처리를 하지 않았음을 확인
                .jsonPath("$.data.items")
                .isArray
        }
    }

    // --- XSS ---

    @Nested
    @DisplayName("A03: XSS 시도 (스킬 제목 생성)")
    inner class Xss {
        @Test
        fun `should_storeAndReturnEscapedOrRaw_when_xssAttemptInTitle`() {
            val (_, token) = registerAndGetToken()
            val xssPayload = "<script>alert('xss')</script>AI 스킬"

            // XSS 페이로드를 포함한 스킬 생성 요청을 전송한다.
            // 서버는 200자 이내이므로 400 대신 201 또는 200을 반환해야 한다.
            // 응답에 <script> 태그가 HTML 미디어 타입 없이 raw JSON 문자열로만 반환되는지 확인한다.
            // (JSON API는 Content-Type: application/json을 반환하므로 브라우저가 HTML로 파싱하지 않음)
            val response =
                client
                    .post()
                    .uri("/api/v1/skills")
                    .header("Authorization", "Bearer $token")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(
                        mapOf(
                            "title" to xssPayload,
                            "description" to "XSS 테스트 스킬 설명입니다.",
                            "license" to "FREE_OPEN",
                        ),
                    ).exchange()
                    .expectStatus()
                    .isCreated
                    .expectHeader()
                    // 응답 Content-Type이 application/json — HTML 렌더링 방지
                    .valueMatches("Content-Type", "application/json.*")
                    .returnResult(String::class.java)

            // X-Content-Type-Options 헤더가 존재하면 브라우저 MIME 스니핑을 방지한다.
            val contentTypeOptions = response.responseHeaders["X-Content-Type-Options"]
            assert(!contentTypeOptions.isNullOrEmpty()) {
                "X-Content-Type-Options 헤더가 없습니다. nosniff 설정을 확인하세요."
            }
        }
    }

    // --- IDOR ---

    @Nested
    @DisplayName("A01: IDOR — 다른 유저 스킬 수정 시도")
    inner class Idor {
        @Test
        fun `should_return403_when_idorAttemptOnOtherUserSkill`() {
            // 피해자 사용자의 스킬을 생성한다.
            val (victimId, _) = registerAndGetToken()
            val victimSkillId = createDraftSkill(victimId)

            // 공격자 사용자의 토큰으로 피해자 스킬 ID를 직접 수정 요청한다.
            val (_, attackerToken) = registerAndGetToken()

            client
                .put()
                .uri("/api/v1/skills/$victimSkillId")
                .header("Authorization", "Bearer $attackerToken")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "title" to "IDOR 공격으로 수정된 제목",
                        "description" to "공격자가 피해자의 스킬을 수정하려는 시도",
                        "license" to "FREE_OPEN",
                    ),
                ).exchange()
                .expectStatus()
                .isForbidden
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(false)
                // 도메인 레이어에서 소유권 검증을 처리하므로 Craft 모듈의 에러 코드가 반환된다 (CR-0012).
                // HTTP 403 상태가 IDOR 방어를 보장한다.
                .jsonPath("$.error.code")
                .isNotEmpty
        }
    }

    // --- 입력 검증 ---

    @Nested
    @DisplayName("A03: 입력 검증 — 200자 초과 title")
    inner class InputValidation {
        @Test
        fun `should_return400_when_titleExceedsMaxLength`() {
            val (_, token) = registerAndGetToken()
            // 201자 title (최대 200자 초과)
            val oversizedTitle = "A".repeat(201)

            client
                .post()
                .uri("/api/v1/skills")
                .header("Authorization", "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "title" to oversizedTitle,
                        "description" to "입력 검증 테스트용 스킬",
                        "license" to "FREE_OPEN",
                    ),
                ).exchange()
                .expectStatus()
                .isBadRequest
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(false)
                .jsonPath("$.error.code")
                .isEqualTo("CM-0002")
        }
    }
}
