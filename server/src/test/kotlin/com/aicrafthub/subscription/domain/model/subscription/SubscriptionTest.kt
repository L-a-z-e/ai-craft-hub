package com.aicrafthub.subscription.domain.model.subscription

import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.Assertions.assertNull
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("Subscription 도메인 모델")
class SubscriptionTest {
    private fun buildSubscription(
        status: SubscriptionStatus = SubscriptionStatus.PAST_DUE,
        retryCount: Int = 0,
        nextRetryAt: Instant? = null,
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
            currentPeriodStart = now.minusSeconds(86400 * 30),
            currentPeriodEnd = now.minusSeconds(3600),
            retryCount = retryCount,
            nextRetryAt = nextRetryAt,
            createdAt = now.minusSeconds(86400 * 30),
            updatedAt = now.minusSeconds(3600),
        )
    }

    @Nested
    @DisplayName("markRetry — Exponential Backoff")
    inner class MarkRetry {
        @Test
        fun `should_scheduleIn4Hours_when_firstRetry`() {
            val sub = buildSubscription(retryCount = 0)
            val now = Instant.now()
            val result = sub.markRetry(now)

            assertEquals(1, result.retryCount)
            assertEquals(SubscriptionStatus.PAST_DUE, result.status)
            assertNotNull(result.nextRetryAt)
            val expectedRetryAt = now.plusSeconds(4 * 3600)
            assertEquals(expectedRetryAt, result.nextRetryAt)
        }

        @Test
        fun `should_scheduleIn12Hours_when_secondRetry`() {
            val sub = buildSubscription(retryCount = 1)
            val now = Instant.now()
            val result = sub.markRetry(now)

            assertEquals(2, result.retryCount)
            val expectedRetryAt = now.plusSeconds(12 * 3600)
            assertEquals(expectedRetryAt, result.nextRetryAt)
        }

        @Test
        fun `should_scheduleIn24Hours_when_thirdRetry`() {
            val sub = buildSubscription(retryCount = 2)
            val now = Instant.now()
            val result = sub.markRetry(now)

            assertEquals(3, result.retryCount)
            val expectedRetryAt = now.plusSeconds(24 * 3600)
            assertEquals(expectedRetryAt, result.nextRetryAt)
        }

        @Test
        fun `should_throwException_when_retryCountExceedsMax`() {
            val sub = buildSubscription(retryCount = Subscription.MAX_RETRY_COUNT)

            assertThrows<IllegalStateException> {
                sub.markRetry(Instant.now())
            }
        }
    }

    @Nested
    @DisplayName("markExpired — 만료 처리")
    inner class MarkExpired {
        @Test
        fun `should_setStatusExpired_when_markExpired`() {
            val sub = buildSubscription(retryCount = 3, nextRetryAt = Instant.now().plusSeconds(3600))
            val result = sub.markExpired()

            assertEquals(SubscriptionStatus.EXPIRED, result.status)
            assertNull(result.nextRetryAt)
            assertEquals(3, result.retryCount)
        }
    }

    @Nested
    @DisplayName("renew — 갱신 성공 시 재시도 리셋")
    inner class Renew {
        @Test
        fun `should_resetRetryFields_when_renewSuccess`() {
            val sub =
                buildSubscription(
                    status = SubscriptionStatus.PAST_DUE,
                    retryCount = 2,
                    nextRetryAt = Instant.now().plusSeconds(7200),
                )
            val result = sub.renew()

            assertEquals(SubscriptionStatus.ACTIVE, result.status)
            assertEquals(0, result.retryCount)
            assertNull(result.nextRetryAt)
        }
    }

    @Nested
    @DisplayName("MAX_RETRY_COUNT 상수")
    inner class MaxRetryCount {
        @Test
        fun `should_be3_when_checkMaxRetryCount`() {
            assertEquals(3, Subscription.MAX_RETRY_COUNT)
        }
    }
}
