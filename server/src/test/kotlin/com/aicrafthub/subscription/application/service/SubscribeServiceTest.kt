package com.aicrafthub.subscription.application.service

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.subscription.application.dto.shared.SubscribeCommand
import com.aicrafthub.subscription.application.port.outbound.subscription.BillingChargeResult
import com.aicrafthub.subscription.application.port.outbound.subscription.BillingKeyResult
import com.aicrafthub.subscription.application.port.outbound.subscription.BillingPort
import com.aicrafthub.subscription.application.port.outbound.subscription.SubscriptionPaymentLogRepository
import com.aicrafthub.subscription.application.port.outbound.subscription.SubscriptionRepository
import com.aicrafthub.subscription.application.service.subscription.SubscribeService
import com.aicrafthub.subscription.domain.model.shared.SubscriptionErrorCode
import com.aicrafthub.subscription.domain.model.subscription.Subscription
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionId
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionPaymentLog
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionPlan
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionStatus
import io.mockk.every
import io.mockk.justRun
import io.mockk.mockk
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import org.springframework.context.ApplicationEventPublisher
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("SubscribeService")
class SubscribeServiceTest {
    private val billingPort = mockk<BillingPort>()
    private val subscriptionRepository = mockk<SubscriptionRepository>()
    private val paymentLogRepository = mockk<SubscriptionPaymentLogRepository>()
    private val eventPublisher = mockk<ApplicationEventPublisher>()
    private lateinit var service: SubscribeService

    private val testUserId = UUID.randomUUID()
    private val testCommand = SubscribeCommand(authKey = "test-auth-key", customerKey = "test-customer-key")

    @BeforeEach
    fun setUp() {
        service = SubscribeService(billingPort, subscriptionRepository, paymentLogRepository, eventPublisher)
    }

    @Nested
    @DisplayName("구독 신청")
    inner class Subscribe {
        @Test
        fun `should_subscribe_when_validRequest`() {
            val subscriptionSlot = slot<Subscription>()
            val logSlot = slot<SubscriptionPaymentLog>()
            val savedSubscription = createTestSubscription(testUserId)

            every { subscriptionRepository.findActiveByUserId(testUserId) } returns null
            every {
                billingPort.issueBillingKey("test-auth-key", "test-customer-key")
            } returns createBillingKeyResult(success = true)
            every {
                billingPort.chargeBilling(
                    billingKey = "billing-key-001",
                    orderId = any(),
                    amount = SubscriptionPlan.MONTHLY_PRICE,
                    orderName = SubscriptionPlan.ORDER_NAME,
                )
            } returns createChargeResult(success = true)
            every { subscriptionRepository.save(capture(subscriptionSlot)) } returns savedSubscription
            every { paymentLogRepository.save(capture(logSlot)) } returns mockk()
            justRun { eventPublisher.publishEvent(any<Any>()) }

            val result = service.subscribe(testCommand, testUserId)

            assertNotNull(result)
            assertEquals(SubscriptionStatus.ACTIVE, result.status)
            assertEquals(testUserId, result.userId)
            verify { subscriptionRepository.save(any()) }
            verify { paymentLogRepository.save(any()) }
            verify { eventPublisher.publishEvent(any<Any>()) }
        }

        @Test
        fun `should_throw_when_alreadySubscribed`() {
            val existingSubscription = createTestSubscription(testUserId)
            every { subscriptionRepository.findActiveByUserId(testUserId) } returns existingSubscription

            val ex =
                assertThrows<BusinessException> {
                    service.subscribe(testCommand, testUserId)
                }
            assertEquals(SubscriptionErrorCode.SUBSCRIPTION_ALREADY_ACTIVE, ex.errorCode)
        }

        @Test
        fun `should_throw_when_billingKeyIssuanceFails`() {
            every { subscriptionRepository.findActiveByUserId(testUserId) } returns null
            every {
                billingPort.issueBillingKey(any(), any())
            } returns createBillingKeyResult(success = false)

            val ex =
                assertThrows<BusinessException> {
                    service.subscribe(testCommand, testUserId)
                }
            assertEquals(SubscriptionErrorCode.BILLING_KEY_ISSUANCE_FAILED, ex.errorCode)
        }

        @Test
        fun `should_throw_when_billingChargeFails`() {
            every { subscriptionRepository.findActiveByUserId(testUserId) } returns null
            every {
                billingPort.issueBillingKey(any(), any())
            } returns createBillingKeyResult(success = true)
            every {
                billingPort.chargeBilling(
                    billingKey = "billing-key-001",
                    orderId = any(),
                    amount = any(),
                    orderName = any(),
                )
            } returns createChargeResult(success = false)

            val ex =
                assertThrows<BusinessException> {
                    service.subscribe(testCommand, testUserId)
                }
            assertEquals(SubscriptionErrorCode.BILLING_CHARGE_FAILED, ex.errorCode)
        }

        @Test
        fun `should_updateUserTier_when_subscribed`() {
            val savedSubscription = createTestSubscription(testUserId)

            every { subscriptionRepository.findActiveByUserId(testUserId) } returns null
            every { billingPort.issueBillingKey(any(), any()) } returns createBillingKeyResult(success = true)
            every {
                billingPort.chargeBilling(
                    billingKey = any(),
                    orderId = any(),
                    amount = any(),
                    orderName = any(),
                )
            } returns createChargeResult(success = true)
            every { subscriptionRepository.save(any()) } returns savedSubscription
            every { paymentLogRepository.save(any()) } returns mockk()
            justRun { eventPublisher.publishEvent(any<Any>()) }

            service.subscribe(testCommand, testUserId)

            // SubscriptionActivatedEvent 발행 → 외부에서 User tier 업데이트를 트리거
            verify { eventPublisher.publishEvent(any<Any>()) }
        }
    }

    private fun createTestSubscription(userId: UUID): Subscription {
        val now = Instant.now()
        return Subscription(
            id = SubscriptionId.generate(),
            internalId = 1L,
            userId = userId,
            billingKey = "billing-key-001",
            status = SubscriptionStatus.ACTIVE,
            planType = SubscriptionPlan.PLAN_NAME,
            planAmount = BigDecimal("9900"),
            currency = "KRW",
            currentPeriodStart = now,
            currentPeriodEnd = now.plusSeconds(SubscriptionPlan.PERIOD_DAYS * 86400),
            createdAt = now,
            updatedAt = now,
        )
    }

    private fun createBillingKeyResult(success: Boolean): BillingKeyResult =
        BillingKeyResult(
            billingKey = if (success) "billing-key-001" else "",
            cardCompany = if (success) "VISA" else null,
            cardNumber = if (success) "1234-****-****-5678" else null,
            success = success,
            failureMessage = if (success) null else "카드 인증 실패",
        )

    private fun createChargeResult(success: Boolean): BillingChargeResult =
        BillingChargeResult(
            paymentKey = if (success) "payment-key-001" else "",
            orderId = "SUB-order-001",
            status = if (success) "DONE" else "FAILED",
            success = success,
            failureMessage = if (success) null else "잔액 부족",
        )
}
