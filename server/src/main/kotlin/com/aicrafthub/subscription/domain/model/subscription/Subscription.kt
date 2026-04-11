package com.aicrafthub.subscription.domain.model.subscription

import com.aicrafthub.common.domain.model.BaseEntity
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/**
 * 구독 애그리거트 루트.
 * 불변 객체로 상태 변경 시 새 인스턴스를 반환한다.
 */
class Subscription(
    id: SubscriptionId,
    val internalId: Long = 0L,
    val userId: UUID,
    val billingKey: String,
    val status: SubscriptionStatus = SubscriptionStatus.ACTIVE,
    val planType: String = SubscriptionPlan.PLAN_NAME,
    val planAmount: BigDecimal? = null,
    val currency: String? = null,
    val currentPeriodStart: Instant,
    val currentPeriodEnd: Instant,
    val cancelledAt: Instant? = null,
    val retryCount: Int = 0,
    val nextRetryAt: Instant? = null,
    createdAt: Instant = Instant.now(),
    updatedAt: Instant = Instant.now(),
) : BaseEntity<SubscriptionId>(id, createdAt, updatedAt) {
    fun isActive(): Boolean = status == SubscriptionStatus.ACTIVE && Instant.now().isBefore(currentPeriodEnd)

    fun hasAccess(): Boolean =
        (status == SubscriptionStatus.ACTIVE || status == SubscriptionStatus.CANCELLED) &&
            Instant.now().isBefore(currentPeriodEnd)

    fun shouldRenew(before: Instant): Boolean = status == SubscriptionStatus.ACTIVE && currentPeriodEnd.isBefore(before)

    fun renew(): Subscription {
        check(status == SubscriptionStatus.ACTIVE || status == SubscriptionStatus.PAST_DUE) {
            "갱신 가능한 상태가 아닙니다: $status"
        }
        val newStart = currentPeriodEnd
        val newEnd = newStart.plusSeconds(SubscriptionPlan.PERIOD_DAYS * 86400)
        return copy(
            status = SubscriptionStatus.ACTIVE,
            currentPeriodStart = newStart,
            currentPeriodEnd = newEnd,
            retryCount = 0,
            nextRetryAt = null,
        )
    }

    fun cancel(): Subscription {
        check(status == SubscriptionStatus.ACTIVE) {
            "취소 가능한 상태가 아닙니다: $status"
        }
        return copy(
            status = SubscriptionStatus.CANCELLED,
            cancelledAt = Instant.now(),
        )
    }

    fun expire(): Subscription =
        copy(
            status = SubscriptionStatus.EXPIRED,
        )

    fun markPastDue(): Subscription =
        copy(
            status = SubscriptionStatus.PAST_DUE,
        )

    /**
     * 결제 실패 후 재시도를 예약한다.
     * Exponential backoff: 1회 실패 → +4h, 2회 → +12h, 3회 → +24h.
     *
     * 호출 전 retryCount < MAX_RETRY_COUNT 확인 필수.
     * retryCount >= MAX_RETRY_COUNT인 경우 markExpired()를 사용해야 한다.
     */
    fun markRetry(now: Instant): Subscription {
        check(retryCount < MAX_RETRY_COUNT) {
            "최대 재시도 횟수($MAX_RETRY_COUNT)를 초과하였습니다. markExpired()를 사용하세요."
        }
        val delayHours = BACKOFF_HOURS[retryCount]
        val next = now.plusSeconds(delayHours * 3600)
        return copy(
            status = SubscriptionStatus.PAST_DUE,
            retryCount = retryCount + 1,
            nextRetryAt = next,
        )
    }

    /**
     * 최대 재시도 초과 후 구독을 만료시킨다.
     */
    fun markExpired(): Subscription =
        copy(
            status = SubscriptionStatus.EXPIRED,
            retryCount = retryCount,
            nextRetryAt = null,
        )

    private fun copy(
        status: SubscriptionStatus = this.status,
        currentPeriodStart: Instant = this.currentPeriodStart,
        currentPeriodEnd: Instant = this.currentPeriodEnd,
        cancelledAt: Instant? = this.cancelledAt,
        retryCount: Int = this.retryCount,
        nextRetryAt: Instant? = this.nextRetryAt,
    ): Subscription =
        Subscription(
            id = id,
            internalId = internalId,
            userId = userId,
            billingKey = billingKey,
            status = status,
            planType = planType,
            planAmount = planAmount,
            currency = currency,
            currentPeriodStart = currentPeriodStart,
            currentPeriodEnd = currentPeriodEnd,
            cancelledAt = cancelledAt,
            retryCount = retryCount,
            nextRetryAt = nextRetryAt,
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )

    companion object {
        private val BACKOFF_HOURS = listOf(4L, 12L, 24L)
        const val MAX_RETRY_COUNT = 3

        fun create(
            userId: UUID,
            billingKey: String,
            planAmount: BigDecimal? = null,
            currency: String? = null,
        ): Subscription {
            val now = Instant.now()
            return Subscription(
                id = SubscriptionId.generate(),
                userId = userId,
                billingKey = billingKey,
                planAmount = planAmount,
                currency = currency,
                currentPeriodStart = now,
                currentPeriodEnd = now.plusSeconds(SubscriptionPlan.PERIOD_DAYS * 86400),
            )
        }
    }
}
