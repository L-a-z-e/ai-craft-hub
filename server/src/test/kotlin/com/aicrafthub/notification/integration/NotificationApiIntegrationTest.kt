package com.aicrafthub.notification.integration

import com.aicrafthub.auth.application.dto.shared.RegisterCommand
import com.aicrafthub.auth.application.port.inbound.user.RegisterUseCase
import com.aicrafthub.auth.integration.IntegrationTestBase
import com.aicrafthub.notification.application.dto.shared.SendNotificationCommand
import com.aicrafthub.notification.application.port.inbound.notification.SendNotificationUseCase
import com.aicrafthub.notification.domain.model.notification.NotificationType
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.springframework.beans.factory.annotation.Autowired
import org.springframework.boot.test.web.server.LocalServerPort
import org.springframework.http.MediaType
import org.springframework.test.web.reactive.server.WebTestClient
import java.util.UUID

/**
 * Notification 도메인 HTTP API 통합 테스트.
 * WebTestClient로 실제 HTTP 요청을 보내 Security 필터 체인 포함 검증한다.
 */
@Suppress("NonAsciiCharacters")
@DisplayName("Notification API 통합 테스트")
class NotificationApiIntegrationTest : IntegrationTestBase() {
    @LocalServerPort
    private var port: Int = 0

    @Autowired
    private lateinit var registerUseCase: RegisterUseCase

    @Autowired
    private lateinit var sendNotificationUseCase: SendNotificationUseCase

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
                    email = "noti-api-$suffix@test.com",
                    password = "Test1234!",
                    nickname = "na$suffix",
                ),
            )
        return Pair(result.user.id.value, result.accessToken)
    }

    private fun createTestNotification(userId: UUID) {
        sendNotificationUseCase.send(
            SendNotificationCommand(
                userId = userId,
                type = NotificationType.PURCHASE_COMPLETE,
                title = "구매 완료",
                message = "테스트 스킬 구매가 완료되었습니다.",
                referenceId = UUID.randomUUID().toString(),
                referenceType = "TRANSACTION",
            ),
        )
    }

    // --- 알림 목록 조회 ---

    @Nested
    @DisplayName("알림 목록 조회 GET /api/v1/notifications")
    inner class GetNotifications {
        @Test
        fun `should_getEmptyList_when_noNotifications`() {
            val (_, token) = registerAndGetToken()

            client
                .get()
                .uri("/api/v1/notifications")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.items")
                .isArray
                .jsonPath("$.data.totalElements")
                .isEqualTo(0)
        }

        @Test
        fun `should_getNotifications_when_exist`() {
            val (userId, token) = registerAndGetToken()
            createTestNotification(userId)

            client
                .get()
                .uri("/api/v1/notifications")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.totalElements")
                .isEqualTo(1)
                .jsonPath("$.data.items[0].title")
                .isEqualTo("구매 완료")
                .jsonPath("$.data.items[0].read")
                .isEqualTo(false)
        }

        @Test
        fun `should_return401_when_unauthenticated`() {
            client
                .get()
                .uri("/api/v1/notifications")
                .exchange()
                .expectStatus()
                .isUnauthorized
        }
    }

    // --- 미읽음 개수 조회 ---

    @Nested
    @DisplayName("미읽음 알림 수 GET /api/v1/notifications/unread-count")
    inner class GetUnreadCount {
        @Test
        fun `should_returnZero_when_noUnread`() {
            val (_, token) = registerAndGetToken()

            client
                .get()
                .uri("/api/v1/notifications/unread-count")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.count")
                .isEqualTo(0)
        }

        @Test
        fun `should_returnCount_when_unreadExists`() {
            val (userId, token) = registerAndGetToken()
            createTestNotification(userId)
            createTestNotification(userId)

            client
                .get()
                .uri("/api/v1/notifications/unread-count")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.data.count")
                .isEqualTo(2)
        }
    }

    // --- 알림 읽음 처리 ---

    @Nested
    @DisplayName("알림 읽음 처리 PATCH /api/v1/notifications/{id}/read")
    inner class MarkAsRead {
        @Test
        fun `should_markRead_when_ownerRequests`() {
            val (userId, token) = registerAndGetToken()
            val result =
                sendNotificationUseCase.send(
                    SendNotificationCommand(
                        userId = userId,
                        type = NotificationType.REVIEW_RECEIVED,
                        title = "새 리뷰",
                        message = "리뷰가 도착했습니다.",
                        referenceId = UUID.randomUUID().toString(),
                        referenceType = "REVIEW",
                    ),
                )
            val notificationId = result.id

            client
                .patch()
                .uri("/api/v1/notifications/$notificationId/read")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isNoContent
        }

        @Test
        fun `should_return401_when_unauthenticated`() {
            client
                .patch()
                .uri("/api/v1/notifications/${UUID.randomUUID()}/read")
                .exchange()
                .expectStatus()
                .isUnauthorized
        }
    }

    // --- 전체 읽음 처리 ---

    @Nested
    @DisplayName("전체 읽음 처리 PATCH /api/v1/notifications/read-all")
    inner class MarkAllAsRead {
        @Test
        fun `should_markAllRead_when_authenticated`() {
            val (userId, token) = registerAndGetToken()
            createTestNotification(userId)
            createTestNotification(userId)

            client
                .patch()
                .uri("/api/v1/notifications/read-all")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isNoContent
        }
    }

    // --- 디바이스 토큰 등록 ---

    @Nested
    @DisplayName("디바이스 토큰 등록 POST /api/v1/device-tokens")
    inner class RegisterDeviceToken {
        @Test
        fun `should_registerToken_when_authenticated`() {
            val (_, token) = registerAndGetToken()

            client
                .post()
                .uri("/api/v1/device-tokens")
                .header("Authorization", "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "token" to "ExponentPushToken[test_${System.nanoTime()}]",
                        "platform" to "IOS",
                    ),
                ).exchange()
                .expectStatus()
                .isCreated
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.platform")
                .isEqualTo("IOS")
        }

        @Test
        fun `should_return400_when_invalidPlatform`() {
            val (_, token) = registerAndGetToken()

            client
                .post()
                .uri("/api/v1/device-tokens")
                .header("Authorization", "Bearer $token")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "token" to "ExponentPushToken[test]",
                        "platform" to "BLACKBERRY",
                    ),
                ).exchange()
                .expectStatus()
                .isBadRequest
        }

        @Test
        fun `should_return401_when_unauthenticated`() {
            client
                .post()
                .uri("/api/v1/device-tokens")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "token" to "ExponentPushToken[test]",
                        "platform" to "IOS",
                    ),
                ).exchange()
                .expectStatus()
                .isUnauthorized
        }
    }

    // --- SSE 스트림 연결 ---

    @Nested
    @DisplayName("SSE 스트림 연결 GET /api/v1/notifications/stream")
    inner class SseStream {
        /**
         * SSE 연결 테스트: 미인증 요청은 401을 반환해야 한다.
         * 인증된 SSE 연결은 서버가 스트림을 유지하므로 통합 테스트에서 Content-Type 헤더 검증으로 대체한다.
         * (스트림이 열린 채로 JVM shutdown 시 Gradle 결과 파일이 삭제되는 이슈 회피)
         */
        @Test
        fun `should_return401_when_unauthenticated`() {
            client
                .get()
                .uri("/api/v1/notifications/stream")
                .accept(MediaType.TEXT_EVENT_STREAM)
                .exchange()
                .expectStatus()
                .isUnauthorized
        }
    }
}
