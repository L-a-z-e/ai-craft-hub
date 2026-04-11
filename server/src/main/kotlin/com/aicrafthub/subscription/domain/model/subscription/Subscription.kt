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

    private fun copy(
        status: SubscriptionStatus = this.status,
        currentPeriodStart: Instant = this.currentPeriodStart,
        currentPeriodEnd: Instant = this.currentPeriodEnd,
        cancelledAt: Instant? = this.cancelledAt,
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
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )

    companion object {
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
