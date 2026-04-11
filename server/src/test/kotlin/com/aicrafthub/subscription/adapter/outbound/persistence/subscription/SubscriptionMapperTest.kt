package com.aicrafthub.subscription.adapter.outbound.persistence.subscription

import com.aicrafthub.subscription.domain.model.subscription.Subscription
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionId
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionStatus
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("SubscriptionMapper Round-trip")
class SubscriptionMapperTest {
    private val mapper = SubscriptionMapper()

    @Test
    fun `should_preserveAllFields_when_roundTrip`() {
        val publicId = UUID.randomUUID()
        val userPublicId = UUID.randomUUID()
        val userInternalId = 18L
        val now = Instant.now()
        val periodStart = now.minusSeconds(86400 * 7)
        val periodEnd = now.plusSeconds(86400 * 23)
        val cancelledAt = now.minusSeconds(3600)

        val original =
            Subscription(
                id = SubscriptionId(publicId),
                internalId = 77L,
                userId = userPublicId,
                billingKey = "billing-key-abc",
                status = SubscriptionStatus.CANCELLED,
                planType = "PRO",
                planAmount = BigDecimal("9900.00"),
                currency = "KRW",
                currentPeriodStart = periodStart,
                currentPeriodEnd = periodEnd,
                cancelledAt = cancelledAt,
                retryCount = 2,
                nextRetryAt = now.plusSeconds(3600),
                createdAt = now,
                updatedAt = now,
            )

        // domain → entity (userInternalId 주입)
        val entity = with(mapper) { original.toJpaEntity(userInternalId = userInternalId) }

        // entity → domain (userPublicId 주입)
        val result = with(mapper) { entity.toDomain(userPublicId = userPublicId) }

        assertEquals(original.id, result.id)
        assertEquals(original.internalId, result.internalId)
        assertEquals(original.userId, result.userId)
        assertEquals(original.billingKey, result.billingKey)
        assertEquals(original.status, result.status)
        assertEquals(original.planType, result.planType)
        assertEquals(original.planAmount, result.planAmount)
        assertEquals(original.currency, result.currency)
        assertEquals(original.currentPeriodStart, result.currentPeriodStart)
        assertEquals(original.currentPeriodEnd, result.currentPeriodEnd)
        assertEquals(original.cancelledAt, result.cancelledAt)
        assertEquals(original.retryCount, result.retryCount)
        assertEquals(original.nextRetryAt, result.nextRetryAt)
        assertEquals(original.createdAt, result.createdAt)
        assertEquals(original.updatedAt, result.updatedAt)
    }

    @Test
    fun `should_preserveAllStatuses_when_roundTrip`() {
        val userPublicId = UUID.randomUUID()
        val now = Instant.now()

        SubscriptionStatus.entries.forEach { status ->
            val original =
                Subscription(
                    id = SubscriptionId(UUID.randomUUID()),
                    internalId = 1L,
                    userId = userPublicId,
                    billingKey = "billing-key",
                    status = status,
                    planType = "PRO",
                    planAmount = null,
                    currency = null,
                    currentPeriodStart = now,
                    currentPeriodEnd = now.plusSeconds(86400 * 30),
                    cancelledAt = null,
                    createdAt = now,
                    updatedAt = now,
                )

            val entity = with(mapper) { original.toJpaEntity(userInternalId = 1L) }
            val result = with(mapper) { entity.toDomain(userPublicId = userPublicId) }

            assertEquals(status, result.status, "SubscriptionStatus $status 보존 실패")
        }
    }

    @Test
    fun `should_preserveNullOptionals_when_roundTrip`() {
        val publicId = UUID.randomUUID()
        val userPublicId = UUID.randomUUID()
        val now = Instant.now()

        val original =
            Subscription(
                id = SubscriptionId(publicId),
                internalId = 1L,
                userId = userPublicId,
                billingKey = "billing-key-minimal",
                status = SubscriptionStatus.ACTIVE,
                planType = "PRO",
                planAmount = null,
                currency = null,
                currentPeriodStart = now,
                currentPeriodEnd = now.plusSeconds(86400 * 30),
                cancelledAt = null,
                createdAt = now,
                updatedAt = now,
            )

        val entity = with(mapper) { original.toJpaEntity(userInternalId = 1L) }
        val result = with(mapper) { entity.toDomain(userPublicId = userPublicId) }

        assertEquals(original.planAmount, result.planAmount)
        assertEquals(original.currency, result.currency)
        assertEquals(original.cancelledAt, result.cancelledAt)
    }
}
