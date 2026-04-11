package com.aicrafthub.subscription.adapter.outbound.persistence.subscription

import com.aicrafthub.subscription.domain.model.subscription.Subscription
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionId
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionStatus
import org.springframework.stereotype.Component
import java.util.UUID

/**
 * 구독 JPA 엔티티 ↔ 도메인 모델 변환.
 */
@Component
class SubscriptionMapper {
    /**
     * JPA 엔티티를 도메인 모델로 변환한다.
     * userPublicId: users.id(Long) → users.public_id(UUID), Adapter에서 전달
     */
    fun SubscriptionJpaEntity.toDomain(userPublicId: UUID): Subscription =
        Subscription(
            id = SubscriptionId(publicId),
            internalId = id,
            userId = userPublicId,
            billingKey = billingKey,
            status =
                runCatching {
                    SubscriptionStatus.valueOf(status)
                }.getOrElse { throw IllegalStateException("잘못된 구독 상태: $status") },
            planType = planType,
            planAmount = planAmount,
            currency = currency,
            currentPeriodStart = currentPeriodStart,
            currentPeriodEnd = currentPeriodEnd,
            cancelledAt = cancelledAt,
            retryCount = retryCount,
            nextRetryAt = nextRetryAt,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )

    /**
     * 도메인 모델을 JPA 엔티티로 변환한다.
     * userInternalId: users.public_id(UUID) → users.id(Long), Adapter에서 전달
     */
    fun Subscription.toJpaEntity(userInternalId: Long): SubscriptionJpaEntity =
        SubscriptionJpaEntity(
            id = internalId,
            publicId = id.value,
            userId = userInternalId,
            billingKey = billingKey,
            status = status.name,
            planType = planType,
            planAmount = planAmount,
            currency = currency,
            currentPeriodStart = currentPeriodStart,
            currentPeriodEnd = currentPeriodEnd,
            cancelledAt = cancelledAt,
            retryCount = retryCount,
            nextRetryAt = nextRetryAt,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )
}
