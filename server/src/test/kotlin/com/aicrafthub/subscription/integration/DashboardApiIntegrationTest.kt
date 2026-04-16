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
import org.springframework.test.web.reactive.server.WebTestClient
import java.util.UUID

/**
 * Creator Dashboard HTTP API 통합 테스트.
 * CreatorStatsAdapter가 실제 DB를 조회하므로 테스트 DB의 빈 상태 기준으로 응답을 검증한다.
 * 인증이 필요한 엔드포인트(JWT Bearer 토큰)를 검증한다.
 */
@Suppress("NonAsciiCharacters")
@DisplayName("Dashboard API 통합 테스트")
@TestInstance(TestInstance.Lifecycle.PER_CLASS)
class DashboardApiIntegrationTest : IntegrationTestBase() {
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
                    email = "dash-api-$suffix@test.com",
                    password = "Test1234!",
                    nickname = "dash$suffix",
                ),
            )
        return Pair(result.user.id.value, result.accessToken)
    }

    // --- 대시보드 요약 ---

    @Nested
    @DisplayName("GET /api/v1/dashboard/summary — 대시보드 요약")
    inner class GetSummary {
        @Test
        fun `should_returnSummary_when_authenticated`() {
            val (_, token) = registerAndGetToken()

            client
                .get()
                .uri("/api/v1/dashboard/summary")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.totalRevenue")
                .isNumber
                .jsonPath("$.data.totalSales")
                .isNumber
                .jsonPath("$.data.totalDownloads")
                .isNumber
        }

        @Test
        fun `should_fail_when_unauthenticated`() {
            client
                .get()
                .uri("/api/v1/dashboard/summary")
                .exchange()
                .expectStatus()
                .isUnauthorized
        }
    }

    // --- 수익 추이 ---

    @Nested
    @DisplayName("GET /api/v1/dashboard/revenue — 수익 추이")
    inner class GetRevenueTrend {
        @Test
        fun `should_returnTrend_when_authenticated`() {
            val (_, token) = registerAndGetToken()

            client
                .get()
                .uri("/api/v1/dashboard/revenue?days=30")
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

        @Test
        fun `should_fail_when_daysOutOfRange`() {
            val (_, token) = registerAndGetToken()

            // days=0 → @Min(1) 위반 → 400 Bad Request
            client
                .get()
                .uri("/api/v1/dashboard/revenue?days=0")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isBadRequest
        }
    }

    // --- 스킬 성과 ---

    @Nested
    @DisplayName("GET /api/v1/dashboard/skills/performance — 스킬 성과")
    inner class GetSkillPerformance {
        @Test
        fun `should_returnPerformance_when_authenticated`() {
            val (_, token) = registerAndGetToken()

            client
                .get()
                .uri("/api/v1/dashboard/skills/performance")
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

        @Test
        fun `should_fail_when_unauthenticated`() {
            client
                .get()
                .uri("/api/v1/dashboard/skills/performance")
                .exchange()
                .expectStatus()
                .isUnauthorized
        }
    }
}
