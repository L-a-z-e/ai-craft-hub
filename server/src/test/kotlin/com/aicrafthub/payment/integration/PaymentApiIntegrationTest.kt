package com.aicrafthub.payment.integration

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
import java.math.BigDecimal
import java.math.RoundingMode
import java.util.UUID

/**
 * Payment 도메인 HTTP API 통합 테스트.
 * MockPGAdapter(mock=true 기본값)를 사용하므로 실제 PG사 연동 없이 결제 플로우를 검증한다.
 */
@Suppress("NonAsciiCharacters")
@DisplayName("Payment API 통합 테스트")
class PaymentApiIntegrationTest : IntegrationTestBase() {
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

    /**
     * 테스트 사용자를 등록하고 (userId, accessToken) 쌍을 반환한다.
     */
    private fun registerAndGetToken(prefix: String = "pay"): Pair<UUID, String> {
        val suffix = System.nanoTime() % 1_000_000_000
        val result =
            registerUseCase.register(
                RegisterCommand(
                    email = "$prefix-$suffix@test.com",
                    password = "Test1234!",
                    nickname = "$prefix$suffix",
                ),
            )
        return Pair(result.user.id.value, result.accessToken)
    }

    /**
     * 유료 PUBLISHED 스킬을 생성한 후 skillId와 price를 반환한다.
     */
    private fun createPaidPublishedSkill(
        authorId: UUID,
        price: BigDecimal = BigDecimal("9900"),
    ): Pair<UUID, BigDecimal> {
        val skillResult =
            createSkillUseCase.create(
                command =
                    CreateSkillCommand(
                        title = "유료 테스트 스킬 ${System.nanoTime()}",
                        description = "결제 통합 테스트용 유료 스킬입니다.",
                        tags = listOf("test", "paid"),
                        license = "PAID_PERSONAL",
                        price = price,
                    ),
                authorId = authorId,
            )
        manageComponentUseCase.createComponent(
            command =
                CreateComponentCommand(
                    skillId = skillResult.id,
                    type = "PROMPT",
                    content = "당신은 결제 테스트 전문가입니다.",
                    orderIndex = 0,
                ),
            authorId = authorId,
        )
        publishSkillUseCase.publish(
            command = PublishSkillCommand(skillId = skillResult.id),
            authorId = authorId,
        )
        return Pair(skillResult.id, price)
    }

    /**
     * POST /api/v1/orders 로 결제를 생성하고 (orderId, confirmedAmount) 쌍을 반환한다.
     *
     * DB 컬럼이 numeric(19,4)이므로 저장 후 읽어온 amount 스케일이 4가 된다.
     * confirm 요청 시 서버에서 `transaction.amount == Money.of(command.amount)` 비교에
     * BigDecimal.equals()가 사용되므로, 스케일을 맞춰 전달해야 한다.
     */
    private fun createPayment(
        buyerToken: String,
        skillId: UUID,
        amount: BigDecimal,
    ): Pair<String, BigDecimal> {
        val responseBody =
            client
                .post()
                .uri("/api/v1/orders")
                .header("Authorization", "Bearer $buyerToken")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "skillId" to skillId.toString(),
                        "amount" to amount,
                    ),
                ).exchange()
                .expectStatus()
                .isCreated
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .returnResult()
                .responseBody

        val body = String(responseBody ?: ByteArray(0))
        // orderId 추출: $.data.orderId
        val orderIdRegex = """"orderId"\s*:\s*"([^"]+)"""".toRegex()
        val orderId =
            orderIdRegex.find(body)?.groupValues?.get(1)
                ?: error("orderId를 응답에서 찾을 수 없습니다. body=$body")
        // DB numeric(19,4) 저장 후 스케일이 4로 고정되므로 confirm 시 동일 스케일 사용
        val confirmedAmount = amount.setScale(4, RoundingMode.HALF_UP)
        return Pair(orderId, confirmedAmount)
    }

    // --- 결제 생성 ---

    @Nested
    @DisplayName("결제 생성 POST /api/v1/orders")
    inner class CreatePayment {
        @Test
        fun `should_createOrder_when_buyerAuthenticated`() {
            val (sellerId, _) = registerAndGetToken("seller")
            val (skillId, price) = createPaidPublishedSkill(sellerId)
            val (_, buyerToken) = registerAndGetToken("buyer")

            client
                .post()
                .uri("/api/v1/orders")
                .header("Authorization", "Bearer $buyerToken")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "skillId" to skillId.toString(),
                        "amount" to price,
                    ),
                ).exchange()
                .expectStatus()
                .isCreated
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.status")
                .isEqualTo("PENDING")
                .jsonPath("$.data.skillId")
                .isEqualTo(skillId.toString())
                .jsonPath("$.data.amount")
                .isEqualTo(price.toDouble())
        }

        @Test
        fun `should_failCreate_when_unauthenticated`() {
            client
                .post()
                .uri("/api/v1/orders")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "skillId" to UUID.randomUUID().toString(),
                        "amount" to 9900,
                    ),
                ).exchange()
                .expectStatus()
                .isUnauthorized
        }

        @Test
        fun `should_failCreate_when_priceMismatch`() {
            val (sellerId, _) = registerAndGetToken("seller")
            val (skillId, _) = createPaidPublishedSkill(sellerId, BigDecimal("9900"))
            val (_, buyerToken) = registerAndGetToken("buyer")

            // 실제 가격(9900)과 다른 금액(5000) 전달 → 400 또는 409
            client
                .post()
                .uri("/api/v1/orders")
                .header("Authorization", "Bearer $buyerToken")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "skillId" to skillId.toString(),
                        "amount" to 5000,
                    ),
                ).exchange()
                .expectStatus()
                .is4xxClientError
        }
    }

    // --- 결제 확인 (승인) ---

    @Nested
    @DisplayName("결제 확인 POST /api/v1/orders/confirm")
    inner class ConfirmPayment {
        @Test
        fun `should_confirmPayment_when_validRequest`() {
            val (sellerId, _) = registerAndGetToken("seller")
            val (skillId, price) = createPaidPublishedSkill(sellerId)
            val (_, buyerToken) = registerAndGetToken("buyer")

            val (orderId, confirmedAmount) = createPayment(buyerToken, skillId, price)

            // MockPGAdapter는 항상 성공 응답 반환
            client
                .post()
                .uri("/api/v1/orders/confirm")
                .header("Authorization", "Bearer $buyerToken")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "orderId" to orderId,
                        "paymentKey" to "mock-payment-key-${System.nanoTime()}",
                        "amount" to confirmedAmount,
                    ),
                ).exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.status")
                .isEqualTo("CONFIRMED")
        }

        @Test
        fun `should_failConfirm_when_unauthenticated`() {
            client
                .post()
                .uri("/api/v1/orders/confirm")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "orderId" to "ORDER-test",
                        "paymentKey" to "mock-key",
                        "amount" to 9900,
                    ),
                ).exchange()
                .expectStatus()
                .isUnauthorized
        }
    }

    // --- 구매 내역 조회 ---

    @Nested
    @DisplayName("구매 내역 조회 GET /api/v1/orders/purchases")
    inner class GetPurchases {
        @Test
        fun `should_returnPurchaseList_when_authenticated`() {
            val (sellerId, _) = registerAndGetToken("seller")
            val (skillId, price) = createPaidPublishedSkill(sellerId)
            val (_, buyerToken) = registerAndGetToken("buyer")

            val (orderId, confirmedAmount) = createPayment(buyerToken, skillId, price)
            // 결제 승인 처리
            client
                .post()
                .uri("/api/v1/orders/confirm")
                .header("Authorization", "Bearer $buyerToken")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "orderId" to orderId,
                        "paymentKey" to "mock-payment-key-${System.nanoTime()}",
                        "amount" to confirmedAmount,
                    ),
                ).exchange()
                .expectStatus()
                .isOk

            client
                .get()
                .uri("/api/v1/orders/purchases")
                .header("Authorization", "Bearer $buyerToken")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.items")
                .isArray
                .jsonPath("$.data.totalElements")
                .isEqualTo(1)
                .jsonPath("$.data.items[0].skillId")
                .isEqualTo(skillId.toString())
        }

        @Test
        fun `should_failGetPurchases_when_unauthenticated`() {
            client
                .get()
                .uri("/api/v1/orders/purchases")
                .exchange()
                .expectStatus()
                .isUnauthorized
        }
    }

    // --- 접근 권한 확인 ---

    @Nested
    @DisplayName("접근 권한 확인 GET /api/v1/orders/purchases/{skillId}/access")
    inner class CheckAccess {
        @Test
        fun `should_returnTrue_when_skillPurchased`() {
            val (sellerId, _) = registerAndGetToken("seller")
            val (skillId, price) = createPaidPublishedSkill(sellerId)
            val (_, buyerToken) = registerAndGetToken("buyer")

            val (orderId, confirmedAmount) = createPayment(buyerToken, skillId, price)
            client
                .post()
                .uri("/api/v1/orders/confirm")
                .header("Authorization", "Bearer $buyerToken")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "orderId" to orderId,
                        "paymentKey" to "mock-payment-key-${System.nanoTime()}",
                        "amount" to confirmedAmount,
                    ),
                ).exchange()
                .expectStatus()
                .isOk

            client
                .get()
                .uri("/api/v1/orders/purchases/$skillId/access")
                .header("Authorization", "Bearer $buyerToken")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.hasAccess")
                .isEqualTo(true)
        }

        @Test
        fun `should_returnFalse_when_skillNotPurchased`() {
            val randomSkillId = UUID.randomUUID()
            val (_, token) = registerAndGetToken("buyer")

            client
                .get()
                .uri("/api/v1/orders/purchases/$randomSkillId/access")
                .header("Authorization", "Bearer $token")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.hasAccess")
                .isEqualTo(false)
        }
    }

    // --- 정산 내역 조회 ---

    @Nested
    @DisplayName("정산 내역 조회 GET /api/v1/settlements")
    inner class GetSettlements {
        @Test
        fun `should_returnSettlementList_when_sellerAuthenticated`() {
            val (sellerId, sellerToken) = registerAndGetToken("seller")
            val (skillId, price) = createPaidPublishedSkill(sellerId)
            val (_, buyerToken) = registerAndGetToken("buyer")

            val (orderId, confirmedAmount) = createPayment(buyerToken, skillId, price)
            client
                .post()
                .uri("/api/v1/orders/confirm")
                .header("Authorization", "Bearer $buyerToken")
                .contentType(MediaType.APPLICATION_JSON)
                .bodyValue(
                    mapOf(
                        "orderId" to orderId,
                        "paymentKey" to "mock-payment-key-${System.nanoTime()}",
                        "amount" to confirmedAmount,
                    ),
                ).exchange()
                .expectStatus()
                .isOk

            // 판매자가 정산 내역 조회
            client
                .get()
                .uri("/api/v1/settlements")
                .header("Authorization", "Bearer $sellerToken")
                .exchange()
                .expectStatus()
                .isOk
                .expectBody()
                .jsonPath("$.success")
                .isEqualTo(true)
                .jsonPath("$.data.items")
                .isArray
                .jsonPath("$.data.totalElements")
                .isEqualTo(1)
                .jsonPath("$.data.items[0].sellerId")
                .isEqualTo(sellerId.toString())
        }

        @Test
        fun `should_failGetSettlements_when_unauthenticated`() {
            client
                .get()
                .uri("/api/v1/settlements")
                .exchange()
                .expectStatus()
                .isUnauthorized
        }
    }
}
