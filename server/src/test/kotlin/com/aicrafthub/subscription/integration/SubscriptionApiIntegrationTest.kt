package com.aicrafthub.subscription.integration

import com.aicrafthub.auth.application.dto.shared.RegisterCommand
import com.aicrafthub.auth.application.port.inbound.user.RegisterUseCase
import com.aicrafthub.auth.integration.IntegrationTestBase
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.TestInstance
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient
import java.util.UUID

/**
 * Subscription HTTP API 통합 테스트.
 * MockBillingAdapter(기본값: app.toss-payments.mock=true)를 통해 결제 흐름을 검증한다.
 * WebTestClient로 실제 Security 필터 체인을 포함한 엔드포인트 동작을 확인한다.
 */
@Suppress("NonAsciiCharacters")
@DisplayName("Subscription API 통합 테스트")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class SubscriptionApiIntegrationTest : IntegrationTestBase() {
    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var registerUseCase: RegisterUseCase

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
                    email = "sub-api-$suffix@test.com",
                    password = "Test1234!",
                    nickname = "sub$suffix",
                ),
            )
        return Pair(result.user.id.value, result.accessToken)
    }

    private fun subscribe(token: String): WebTestClient.ResponseSpec =
        client
            .post()
            .uri("/api/v1/subscriptions")
            .header("Authorization", "Bearer $token")
            .contentType(MediaType.APPLICATION_JSON)
            .bodyValue(
                mapOf(
                    "authKey" to "mock-auth-key",
                    "customerKey" to "mock-customer-key",
                ),
            ).exchange()

    // --- 구독 신청 ---

    @Nested
    @DisplayName("POST /api/v1/subscriptions — 구독 신청")
    inner class Subscribe {
        @Test
        fun `should_subscribe_when_authenticated`() {
            val (_, token) = registerAndGetToken()

            subscribe(token)
                .expectStatus()
                .isCreated
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.status")
                .isEqualTo("ACTIVE")
                .jsonPath("$.data.planType")
                .isEqualTo("PRO")
        }

        @Test
        fun `should_fail_when_unauthenticated`() {
            client
                .post()
                .uri("/api/v1/subscriptions")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "authKey" to "mock-auth-key",
                        "customerKey" to "mock-customer-key",
                    ),
                ).exchange()
                .expectStatus()
                .isUnauthorized
        }

        @Test
        fun `should_fail_when_alreadySubscribed`() {
            val (_, token) = registerAndGetToken()

            // 첫 번째 구독 신청 성공
            subscribe(token).expectStatus().isCreated

            // 중복 구독 신청 → 409 Conflict
            subscribe(token)
                .expectStatus()
                .isEqualTo(409)
        }

        @Test
        fun `should_fail_when_requestBodyInvalid`() {
            val (_, token) = registerAndGetToken()

            // authKey 빈 문자열 → @NotBlank 검증 실패 → 400 Bad Request
            client
                .post()
                .uri("/api/v1/subscriptions")
                .header("Authorization", "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(mapOf("authKey" to "", "customerKey" to "valid-key"))
                .exchange()
                .expectStatus()
                .isBadRequest
        }
    }

    // --- 내 구독 조회 ---

    @Nested
    @DisplayName("GET /api/v1/subscriptions/me — 내 구독 조회")
    inner class GetMySubscription {
        @Test
        fun `should_returnSubscription_when_subscribed`() {
            val (_, token) = registerAndGetToken()
            subscribe(token).expectStatus().isCreated

            client
                .get()
                .uri("/api/v1/subscriptions/me")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.status")
                .isEqualTo("ACTIVE")
        }

        @Test
        fun `should_returnNullData_when_notSubscribed`() {
            val (_, token) = registerAndGetToken()

            client
                .get()
                .uri("/api/v1/subscriptions/me")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data")
                .doesNotExist()
        }

        @Test
        fun `should_fail_when_unauthenticated`() {
            client
                .get()
                .uri("/api/v1/subscriptions/me")
                .exchange()
                .expectStatus()
                .isUnauthorized
        }
    }

    // --- 구독 취소 ---

    @Nested
    @DisplayName("DELETE /api/v1/subscriptions/me — 구독 취소")
    inner class CancelSubscription {
        @Test
        fun `should_cancel_when_subscribed`() {
            val (_, token) = registerAndGetToken()
            subscribe(token).expectStatus().isCreated

            client
                .delete()
                .uri("/api/v1/subscriptions/me")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.status")
                .isEqualTo("CANCELLED")
        }

        @Test
        fun `should_fail_when_notSubscribed`() {
            val (_, token) = registerAndGetToken()

            // 활성 구독 없이 취소 시도 → 404
            client
                .delete()
                .uri("/api/v1/subscriptions/me")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isNotFound
        }
    }

    // --- 결제 이력 조회 ---

    @Nested
    @DisplayName("GET /api/v1/subscriptions/me/payment-logs — 결제 이력 조회")
    inner class GetPaymentLogs {
        @Test
        fun `should_returnLogs_when_subscribed`() {
            val (_, token) = registerAndGetToken()
            subscribe(token).expectStatus().isCreated

            client
                .get()
                .uri("/api/v1/subscriptions/me/payment-logs")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data")
                .isArray
                .jsonPath("$.data[0].status")
                .isEqualTo("SUCCESS")
        }

        @Test
        fun `should_returnEmpty_when_notSubscribed`() {
            val (_, token) = registerAndGetToken()

            client
                .get()
                .uri("/api/v1/subscriptions/me/payment-logs")
                .header("Authorization", "Bearer $token")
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
}
