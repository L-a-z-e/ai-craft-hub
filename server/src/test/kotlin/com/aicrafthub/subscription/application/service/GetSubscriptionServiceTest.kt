package com.aicrafthub.subscription.application.service

import com.aicrafthub.subscription.application.port.outbound.subscription.SubscriptionPaymentLogRepository
import com.aicrafthub.subscription.application.port.outbound.subscription.SubscriptionRepository
import com.aicrafthub.subscription.application.service.subscription.GetSubscriptionService
import com.aicrafthub.subscription.domain.model.subscription.PaymentLogStatus
import com.aicrafthub.subscription.domain.model.subscription.Subscription
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionId
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionPaymentLog
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionPlan
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionStatus
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("GetSubscriptionService")
class GetSubscriptionServiceTest {
    private val subscriptionRepository = mockk<SubscriptionRepository>()
    private val paymentLogRepository = mockk<SubscriptionPaymentLogRepository>()
    private lateinit var service: GetSubscriptionService

    @BeforeEach
    fun setUp() {
        service = GetSubscriptionService(subscriptionRepository, paymentLogRepository)
    }

    @Nested
    @DisplayName("구독 조회 — getByUserId")
    inner class GetByUserId {
        @Test
        fun `should_returnResult_when_subscriptionExists`() {
            val userId = UUID.randomUUID()
            val subscription = createTestSubscription(userId, SubscriptionStatus.ACTIVE)

            every { subscriptionRepository.findByUserId(userId) } returns subscription

            val result = service.getByUserId(userId)

            assertNotNull(result)
            assertEquals(userId, result!!.userId)
            assertEquals(SubscriptionStatus.ACTIVE, result.status)
            assertEquals(SubscriptionPlan.PLAN_NAME, result.planType)
        }

        @Test
        fun `should_returnNull_when_noSubscription`() {
            val userId = UUID.randomUUID()

            every { subscriptionRepository.findByUserId(userId) } returns null

            val result = service.getByUserId(userId)

            assertNull(result)
        }

        @Test
        fun `should_returnCancelledSubscription_when_cancelled`() {
            val userId = UUID.randomUUID()
            // createTestSubscription(CANCELLED)은 이미 cancelledAt을 now로 설정함
            val cancelledSubscription = createTestSubscription(userId, SubscriptionStatus.CANCELLED)

            every { subscriptionRepository.findByUserId(userId) } returns cancelledSubscription

            val result = service.getByUserId(userId)

            assertNotNull(result)
            assertEquals(SubscriptionStatus.CANCELLED, result!!.status)
            assertNotNull(result.cancelledAt)
        }
    }

    @Nested
    @DisplayName("결제 로그 조회 — getPaymentLogs")
    inner class GetPaymentLogs {
        @Test
        fun `should_returnLogs_when_subscriptionExists`() {
            val userId = UUID.randomUUID()
            val subscription = createTestSubscription(userId, SubscriptionStatus.ACTIVE)
            val logs =
                listOf(
                    createSuccessLog(subscription.id),
                    createFailureLog(subscription.id),
                )

            every { subscriptionRepository.findByUserId(userId) } returns subscription
            every { paymentLogRepository.findBySubscriptionId(subscription.id) } returns logs

            val result = service.getPaymentLogs(userId)

            assertEquals(2, result.size)
            assertEquals(PaymentLogStatus.SUCCESS, result[0].status)
            assertEquals(PaymentLogStatus.FAILED, result[1].status)
            verify { paymentLogRepository.findBySubscriptionId(subscription.id) }
        }

        @Test
        fun `should_returnEmpty_when_noSubscription`() {
            val userId = UUID.randomUUID()

            every { subscriptionRepository.findByUserId(userId) } returns null

            val result = service.getPaymentLogs(userId)

            assertTrue(result.isEmpty())
            // 구독이 없으면 paymentLogRepository는 호출되지 않아야 함
            verify(exactly = 0) { paymentLogRepository.findBySubscriptionId(any()) }
        }
    }

    // --- 헬퍼 ---

    private fun createTestSubscription(
        userId: UUID,
        status: SubscriptionStatus = SubscriptionStatus.ACTIVE,
    ): Subscription {
        val now = Instant.now()
        return Subscription(
            id = SubscriptionId.generate(),
            internalId = 1L,
            userId = userId,
            billingKey = "billing-key-test",
            status = status,
            planType = SubscriptionPlan.PLAN_NAME,
            planAmount = BigDecimal("9900"),
            currency = "KRW",
            currentPeriodStart = now,
            currentPeriodEnd = now.plusSeconds(SubscriptionPlan.PERIOD_DAYS * 86400),
            cancelledAt = if (status == SubscriptionStatus.CANCELLED) now else null,
            createdAt = now,
            updatedAt = now,
        )
    }

    private fun createSuccessLog(subscriptionId: SubscriptionId): SubscriptionPaymentLog =
        SubscriptionPaymentLog.success(
            subscriptionId = subscriptionId,
            pgOrderId = "SUB-order-success-001",
            amount = BigDecimal("9900"),
            paymentKey = "payment-key-001",
        )

    private fun createFailureLog(subscriptionId: SubscriptionId): SubscriptionPaymentLog =
        SubscriptionPaymentLog.failure(
            subscriptionId = subscriptionId,
            pgOrderId = "SUB-order-failure-001",
            amount = BigDecimal("9900"),
            reason = "잔액 부족",
        )
}
