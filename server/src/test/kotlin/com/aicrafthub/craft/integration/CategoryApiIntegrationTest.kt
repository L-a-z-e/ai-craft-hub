package com.aicrafthub.craft.integration

import com.aicrafthub.auth.integration.IntegrationTestBase
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.test.web.reactive.server.WebTestClient

/**
 * 카테고리 HTTP API 통합 테스트.
 * WebTestClient로 실제 HTTP 요청을 보내 Security 필터 체인 포함 검증.
 */
@Suppress("NonAsciiCharacters")
@DisplayName("Category API 통합 테스트")
class CategoryApiIntegrationTest : IntegrationTestBase() {
    @LocalServerPort
    private var port: Int = 0

    private val client: WebTestClient by lazy {
        WebTestClient
            .bindToServer()
            .baseUrl("http://localhost:$port")
            .build()
    }

    @Nested
    @DisplayName("카테고리 목록 조회")
    inner class ListCategories {
        @Test
        fun `should_listCategories_when_public`() {
            // 인증 없이 GET 요청 — 빈 배열이어도 200 반환
            client
                .get()
                .uri("/api/v1/categories")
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
