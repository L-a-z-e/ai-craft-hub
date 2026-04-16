package com.aicrafthub.auth.integration

import com.aicrafthub.auth.application.dto.shared.RegisterCommand
import com.aicrafthub.auth.application.port.inbound.user.RegisterUseCase
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient

/**
 * Auth 도메인 HTTP API 통합 테스트.
 * WebTestClient로 실제 HTTP 요청을 보내 Security 필터 체인 포함 검증.
 */
@Suppress("NonAsciiCharacters")
@DisplayName("Auth API 통합 테스트")
class AuthApiIntegrationTest : IntegrationTestBase() {
    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var registerUseCase: RegisterUseCase

    @Autowired
    private lateinit var tokenProvider: com.aicrafthub.auth.application.port.outbound.session.TokenProvider

    private val client: WebTestClient by lazy {
        WebTestClient
            .bindToServer()
            .baseUrl("http://localhost:$port")
            .build()
    }

    @Nested
    @DisplayName("회원가입")
    inner class Register {
        @Test
        fun `should_register_when_validInput`() {
            val suffix = System.nanoTime() % 1_000_000_000

            val result =
                client
                    .post()
                    .uri("/api/v1/auth/register")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(
                        mapOf(
                            "email" to "reg-$suffix@test.com",
                            "password" to "Test1234!",
                            "nickname" to "rg$suffix",
                        ),
                    ).exchange()
                    .expectStatus()
                    .isOk
                    .expectBody()
                    .jsonPath("$.success")
                    .isEqualTo(true)
                    .returnResult()

            val setCookies = result.responseHeaders["Set-Cookie"]
            assertNotNull(setCookies)
            assertTrue(setCookies!!.any { it.contains("access_token") })
        }

        @Test
        fun `should_failRegister_when_duplicateEmail`() {
            val suffix = System.nanoTime() % 1_000_000_000
            val body =
                mapOf(
                    "email" to "dup-$suffix@test.com",
                    "password" to "Test1234!",
                    "nickname" to "dp$suffix",
                )

            // 1차 가입
            client
                .post()
                .uri("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body)
                .exchange()
                .expectStatus()
                .isOk

            // 2차 가입 (중복)
            client
                .post()
                .uri("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(body + ("nickname" to "dp2$suffix"))
                .exchange()
                .expectStatus()
                .isEqualTo(409)
        }

        @Test
        fun `should_failRegister_when_invalidEmail`() {
            client
                .post()
                .uri("/api/v1/auth/register")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "email" to "not-an-email",
                        "password" to "Test1234!",
                        "nickname" to "badmail",
                    ),
                ).exchange()
                .expectStatus()
                .isBadRequest
        }
    }

    @Nested
    @DisplayName("로그인")
    inner class Login {
        @Test
        fun `should_login_when_validCredentials`() {
            val email = registerTestUser()

            val result =
                client
                    .post()
                    .uri("/api/v1/auth/login")
                    .contentType(MediaType.APPLICATION_JSON)
                    .bodyValue(mapOf("email" to email, "password" to "Test1234!"))
                    .exchange()
                    .expectStatus()
                    .isOk
                    .expectBody()
                    .jsonPath("$.success")
                    .isEqualTo(true)
                    .returnResult()

            val setCookies = result.responseHeaders["Set-Cookie"]
            assertNotNull(setCookies)
            assertTrue(setCookies!!.any { it.contains("access_token") })
        }

        @Test
        fun `should_failLogin_when_wrongPassword`() {
            val email = registerTestUser()

            client
                .post()
                .uri("/api/v1/auth/login")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(mapOf("email" to email, "password" to "WrongPass1!"))
                .exchange()
                .expectStatus()
                .isUnauthorized
        }
    }

    @Nested
    @DisplayName("보안 경계")
    inner class SecurityBoundary {
        @Test
        fun `should_return401_when_unauthenticated`() {
            client
                .get()
                .uri("/api/v1/users/me")
                .exchange()
                .expectStatus()
                .isUnauthorized
        }

        @Test
        fun `should_allowPublicEndpoints_when_unauthenticated`() {
            client
                .get()
                .uri("/api/v1/health")
                .exchange()
                .expectStatus()
                .isOk
        }
    }

    // --- 헬퍼 ---

    private fun registerTestUser(): String {
        val suffix = System.nanoTime() % 1_000_000_000
        val email = "api-$suffix@test.com"

        client
            .post()
            .uri("/api/v1/auth/register")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(
                mapOf(
                    "email" to email,
                    "password" to "Test1234!",
                    "nickname" to "ap$suffix",
                ),
            ).exchange()
            .expectStatus()
            .isOk

        return email
    }

    private fun loginAndGetAccessToken(): String {
        val suffix = System.nanoTime() % 1_000_000_000
        val result =
            registerUseCase.register(
                RegisterCommand(
                    email = "tok-$suffix@test.com",
                    password = "Test1234!",
                    nickname = "tk$suffix",
                ),
            )
        // 토큰 유효성 확인
        val claims = tokenProvider.validateAccessToken(result.accessToken)
        assertNotNull(claims, "생성된 토큰이 유효해야 한다")
        return result.accessToken
    }
}
