package com.aicrafthub.subscription.adapter.outbound.persistence

import com.aicrafthub.subscription.application.port.outbound.SubscriptionPaymentLogRepository
import com.aicrafthub.subscription.domain.model.PaymentLogStatus
import com.aicrafthub.subscription.domain.model.SubscriptionId
import com.aicrafthub.subscription.domain.model.SubscriptionPaymentLog
import org.springframework.stereotype.Repository

@Repository
class SubscriptionPaymentLogRepositoryAdapter(
    private val jpaRepository: SubscriptionPaymentLogJpaRepository,
) : SubscriptionPaymentLogRepository {
    override fun save(log: SubscriptionPaymentLog): SubscriptionPaymentLog {
        val entity = log.toJpaEntity()
        val saved = jpaRepository.save(entity)
        return saved.toDomain()
    }

    override fun findBySubscriptionId(subscriptionId: SubscriptionId): List<SubscriptionPaymentLog> =
        jpaRepository.findBySubscriptionIdOrderByCreatedAtDesc(subscriptionId.value).map { it.toDomain() }

    private fun SubscriptionPaymentLog.toJpaEntity(): SubscriptionPaymentLogJpaEntity =
        SubscriptionPaymentLogJpaEntity(
            id = id,
            subscriptionId = subscriptionId.value,
            orderId = orderId,
            amount = amount,
            status = status.name,
            paymentKey = paymentKey,
            failureReason = failureReason,
            createdAt = createdAt,
        )

    private fun SubscriptionPaymentLogJpaEntity.toDomain(): SubscriptionPaymentLog =
        SubscriptionPaymentLog(
            id = id,
            subscriptionId = SubscriptionId(subscriptionId),
            orderId = orderId,
            amount = amount,
            status =
                runCatching {
                    PaymentLogStatus.valueOf(status)
                }.getOrDefault(PaymentLogStatus.FAILED),
            paymentKey = paymentKey,
            failureReason = failureReason,
            createdAt = createdAt,
        )
}
