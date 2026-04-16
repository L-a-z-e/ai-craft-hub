package com.aicrafthub.subscription.application.service

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.subscription.application.port.outbound.subscription.SubscriptionRepository
import com.aicrafthub.subscription.application.service.subscription.CancelSubscriptionService
import com.aicrafthub.subscription.domain.model.shared.SubscriptionErrorCode
import com.aicrafthub.subscription.domain.model.subscription.Subscription
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionId
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionPlan
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionStatus
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertTrue
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("CancelSubscriptionService")
class CancelSubscriptionServiceTest {
    private val subscriptionRepository = mockk<SubscriptionRepository>()
    private lateinit var service: CancelSubscriptionService

    @BeforeEach
    fun setUp() {
        service = CancelSubscriptionService(subscriptionRepository)
    }

    @Nested
    @DisplayName("구독 취소")
    inner class Cancel {
        @Test
        fun `should_cancel_when_active`() {
            val userId = UUID.randomUUID()
            val activeSubscription = createTestSubscription(userId, SubscriptionStatus.ACTIVE)
            val cancelledSubscription = activeSubscription.cancel()

            every { subscriptionRepository.findActiveByUserId(userId) } returns activeSubscription
            every { subscriptionRepository.save(any()) } returns cancelledSubscription

            val result = service.cancel(userId)

            assertEquals(SubscriptionStatus.CANCELLED, result.status)
            assertNotNull(result.cancelledAt)
            verify { subscriptionRepository.save(any()) }
        }

        @Test
        fun `should_throw_when_noActiveSubscription`() {
            val userId = UUID.randomUUID()
            every { subscriptionRepository.findActiveByUserId(userId) } returns null

            val ex =
                assertThrows<BusinessException> {
                    service.cancel(userId)
                }
            assertEquals(SubscriptionErrorCode.SUBSCRIPTION_NOT_FOUND, ex.errorCode)
        }

        @Test
        fun `should_throw_when_alreadyCancelled`() {
            val userId = UUID.randomUUID()
            // findActiveByUserId는 CANCELLED 상태를 반환하지 않지만,
            // 도메인 cancel() 자체의 guard를 확인하기 위해 CANCELLED 상태 구독으로 직접 cancel() 호출
            val cancelledSubscription = createTestSubscription(userId, SubscriptionStatus.CANCELLED)

            assertThrows<IllegalStateException> {
                cancelledSubscription.cancel()
            }
        }

        @Test
        fun `should_keepAccessUntilPeriodEnd_when_cancelled`() {
            val userId = UUID.randomUUID()
            val futureEnd = Instant.now().plusSeconds(86400 * 15)
            val activeSubscription =
                createTestSubscription(
                    userId = userId,
                    status = SubscriptionStatus.ACTIVE,
                    periodEnd = futureEnd,
                )
            val cancelledSubscription = activeSubscription.cancel()

            every { subscriptionRepository.findActiveByUserId(userId) } returns activeSubscription
            every { subscriptionRepository.save(any()) } returns cancelledSubscription

            val result = service.cancel(userId)

            assertEquals(SubscriptionStatus.CANCELLED, result.status)
            // 취소 후에도 기간 만료일은 변경되지 않아 기간 내 접근 가능
            assertTrue(result.currentPeriodEnd.isAfter(Instant.now()))
        }
    }

    private fun createTestSubscription(
        userId: UUID,
        status: SubscriptionStatus = SubscriptionStatus.ACTIVE,
        periodEnd: Instant = Instant.now().plusSeconds(SubscriptionPlan.PERIOD_DAYS * 86400),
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
            currentPeriodEnd = periodEnd,
            cancelledAt = if (status == SubscriptionStatus.CANCELLED) now else null,
            createdAt = now,
            updatedAt = now,
        )
    }
}
