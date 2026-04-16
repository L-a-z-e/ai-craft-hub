package com.aicrafthub.subscription.application.service

import com.aicrafthub.common.domain.event.SubscriptionActivatedEvent
import com.aicrafthub.common.domain.event.SubscriptionExpiredEvent
import com.aicrafthub.subscription.application.port.outbound.subscription.BillingChargeResult
import com.aicrafthub.subscription.application.port.outbound.subscription.BillingPort
import com.aicrafthub.subscription.application.port.outbound.subscription.SubscriptionPaymentLogRepository
import com.aicrafthub.subscription.application.port.outbound.subscription.SubscriptionRepository
import com.aicrafthub.subscription.application.service.subscription.SubscriptionRenewalProcessor
import com.aicrafthub.subscription.domain.model.subscription.Subscription
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionId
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
import org.springframework.context.ApplicationEventPublisher
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("SubscriptionRenewalProcessor")
class SubscriptionRenewalProcessorTest {
    private val subscriptionRepository = mockk<SubscriptionRepository>()
    private val billingPort = mockk<BillingPort>()
    private val paymentLogRepository = mockk<SubscriptionPaymentLogRepository>()
    private val eventPublisher = mockk<ApplicationEventPublisher>()
    private lateinit var processor: SubscriptionRenewalProcessor

    @BeforeEach
    fun setUp() {
        processor =
            SubscriptionRenewalProcessor(
                subscriptionRepository = subscriptionRepository,
                billingPort = billingPort,
                paymentLogRepository = paymentLogRepository,
                eventPublisher = eventPublisher,
            )
    }

    @Nested
    @DisplayName("갱신 처리 — renewSingle")
    inner class RenewSingle {
        @Test
        fun `should_renew_when_billingSuccess`() {
            val subscription = createTestSubscription(status = SubscriptionStatus.ACTIVE)
            val renewedSubscription = subscription.renew()
            val activatedEventSlot = slot<SubscriptionActivatedEvent>()

            every {
                billingPort.chargeBilling(
                    billingKey = subscription.billingKey,
                    orderId = any(),
                    amount = SubscriptionPlan.MONTHLY_PRICE,
                    orderName = SubscriptionPlan.ORDER_NAME,
                )
            } returns createChargeResult(success = true)
            every { subscriptionRepository.save(any()) } returns renewedSubscription
            every { paymentLogRepository.save(any()) } returns mockk()
            justRun { eventPublisher.publishEvent(any<Any>()) }

            processor.renewSingle(subscription)

            verify { subscriptionRepository.save(any()) }
            verify { paymentLogRepository.save(any()) }
            verify { eventPublisher.publishEvent(any<Any>()) }
        }

        @Test
        fun `should_incrementRetry_when_billingFails`() {
            val subscription = createTestSubscription(status = SubscriptionStatus.ACTIVE, retryCount = 0)
            val savedSlot = slot<Subscription>()

            every {
                billingPort.chargeBilling(
                    billingKey = subscription.billingKey,
                    orderId = any(),
                    amount = any(),
                    orderName = any(),
                )
            } returns createChargeResult(success = false)
            every { paymentLogRepository.save(any()) } returns mockk()
            every { subscriptionRepository.save(capture(savedSlot)) } returns mockk()

            processor.renewSingle(subscription)

            verify { paymentLogRepository.save(any()) }
            verify { subscriptionRepository.save(any()) }
            assertEquals(SubscriptionStatus.PAST_DUE, savedSlot.captured.status)
            assertEquals(1, savedSlot.captured.retryCount)
            assertNotNull(savedSlot.captured.nextRetryAt)
        }

        @Test
        fun `should_expire_when_maxRetryExceeded`() {
            val subscription =
                createTestSubscription(
                    status = SubscriptionStatus.PAST_DUE,
                    retryCount = Subscription.MAX_RETRY_COUNT,
                )
            val savedSlot = slot<Subscription>()
            val expiredEventSlot = slot<SubscriptionExpiredEvent>()

            every {
                billingPort.chargeBilling(
                    billingKey = subscription.billingKey,
                    orderId = any(),
                    amount = any(),
                    orderName = any(),
                )
            } returns createChargeResult(success = false)
            every { paymentLogRepository.save(any()) } returns mockk()
            every { subscriptionRepository.save(capture(savedSlot)) } returns mockk()
            justRun { eventPublisher.publishEvent(any<Any>()) }

            processor.renewSingle(subscription)

            verify { paymentLogRepository.save(any()) }
            verify { subscriptionRepository.save(any()) }
            verify { eventPublisher.publishEvent(any<Any>()) }
            assertEquals(SubscriptionStatus.EXPIRED, savedSlot.captured.status)
        }

        @Test
        fun `should_incrementRetryCount_when_secondBillingFail`() {
            val subscription =
                createTestSubscription(
                    status = SubscriptionStatus.PAST_DUE,
                    retryCount = 1,
                )
            val savedSlot = slot<Subscription>()

            every {
                billingPort.chargeBilling(
                    billingKey = subscription.billingKey,
                    orderId = any(),
                    amount = any(),
                    orderName = any(),
                )
            } returns createChargeResult(success = false)
            every { paymentLogRepository.save(any()) } returns mockk()
            every { subscriptionRepository.save(capture(savedSlot)) } returns mockk()

            processor.renewSingle(subscription)

            assertEquals(2, savedSlot.captured.retryCount)
            assertEquals(SubscriptionStatus.PAST_DUE, savedSlot.captured.status)
        }
    }

    @Nested
    @DisplayName("취소 구독 만료 처리 — expireCancelled")
    inner class ExpireCancelled {
        @Test
        fun `should_expire_when_cancelledAndPeriodEnded`() {
            val subscription = createTestSubscription(status = SubscriptionStatus.CANCELLED)
            val savedSlot = slot<Subscription>()

            every { subscriptionRepository.save(capture(savedSlot)) } returns mockk()
            justRun { eventPublisher.publishEvent(any<Any>()) }

            processor.expireCancelled(subscription)

            verify { subscriptionRepository.save(any()) }
            verify { eventPublisher.publishEvent(any<Any>()) }
            assertEquals(SubscriptionStatus.EXPIRED, savedSlot.captured.status)
        }
    }

    private fun createTestSubscription(
        status: SubscriptionStatus = SubscriptionStatus.ACTIVE,
        retryCount: Int = 0,
    ): Subscription {
        val now = Instant.now()
        return Subscription(
            id = SubscriptionId.generate(),
            internalId = 1L,
            userId = UUID.randomUUID(),
            billingKey = "billing-key-test",
            status = status,
            planType = SubscriptionPlan.PLAN_NAME,
            planAmount = BigDecimal("9900"),
            currency = "KRW",
            currentPeriodStart = now.minusSeconds(SubscriptionPlan.PERIOD_DAYS * 86400),
            currentPeriodEnd = now.minusSeconds(3600),
            retryCount = retryCount,
            createdAt = now.minusSeconds(SubscriptionPlan.PERIOD_DAYS * 86400),
            updatedAt = now.minusSeconds(3600),
        )
    }

    private fun createChargeResult(success: Boolean): BillingChargeResult =
        BillingChargeResult(
            paymentKey = if (success) "payment-key-001" else "",
            orderId = "SUB-RENEW-order-001",
            status = if (success) "DONE" else "FAILED",
            success = success,
            failureMessage = if (success) null else "잔액 부족",
        )
}
