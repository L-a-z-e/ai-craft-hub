package com.aicrafthub.subscription.adapter.outbound.persistence.subscription

import com.aicrafthub.subscription.application.port.outbound.subscription.SubscriptionPaymentLogRepository
import com.aicrafthub.subscription.domain.model.subscription.PaymentLogStatus
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionId
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionPaymentLog
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository

@Repository
class SubscriptionPaymentLogRepositoryAdapter(
    private val jpaRepository: SubscriptionPaymentLogJpaRepository,
    private val jdbcTemplate: JdbcTemplate,
) : SubscriptionPaymentLogRepository {
    override fun save(log: SubscriptionPaymentLog): SubscriptionPaymentLog {
        val internalSubscriptionId = resolveSubscriptionInternalId(log.subscriptionId) ?: 0L
        val entity = log.toJpaEntity(internalSubscriptionId)
        val saved = jpaRepository.save(entity)
        val subscriptionPublicId = resolveSubscriptionPublicId(saved.subscriptionId) ?: log.subscriptionId
        return saved.toDomain(subscriptionPublicId)
    }

    override fun findBySubscriptionId(subscriptionId: SubscriptionId): List<SubscriptionPaymentLog> {
        val internalSubscriptionId = resolveSubscriptionInternalId(subscriptionId) ?: return emptyList()
        return jpaRepository
            .findBySubscriptionIdOrderByCreatedAtDesc(internalSubscriptionId)
            .map { it.toDomain(subscriptionId) }
    }

    private fun SubscriptionPaymentLog.toJpaEntity(subscriptionInternalId: Long): SubscriptionPaymentLogJpaEntity =
        SubscriptionPaymentLogJpaEntity(
            id = id,
            subscriptionId = subscriptionInternalId,
            pgOrderId = pgOrderId,
            amount = amount,
            status = status.name,
            pgProvider = pgProvider,
            currency = currency,
            paymentKey = paymentKey,
            failureReason = failureReason,
            pspRawData = pspRawData,
            createdAt = createdAt,
        )

    private fun SubscriptionPaymentLogJpaEntity.toDomain(subscriptionId: SubscriptionId): SubscriptionPaymentLog =
        SubscriptionPaymentLog(
            id = id,
            subscriptionId = subscriptionId,
            pgOrderId = pgOrderId,
            amount = amount,
            status =
                runCatching {
                    PaymentLogStatus.valueOf(status)
                }.getOrDefault(PaymentLogStatus.FAILED),
            pgProvider = pgProvider,
            currency = currency,
            paymentKey = paymentKey,
            failureReason = failureReason,
            pspRawData = pspRawData,
            createdAt = createdAt,
        )

    /** subscriptions.public_id(UUID) → subscriptions.id(Long) 조회 */
    private fun resolveSubscriptionInternalId(subscriptionId: SubscriptionId): Long? =
        jdbcTemplate
            .query(
                "SELECT id FROM subscriptions WHERE public_id = ?",
                { rs, _ -> rs.getLong("id") },
                subscriptionId.value,
            ).firstOrNull()

    /** subscriptions.id(Long) → SubscriptionId(UUID) 조회 */
    private fun resolveSubscriptionPublicId(internalId: Long): SubscriptionId? =
        jdbcTemplate
            .query(
                "SELECT public_id FROM subscriptions WHERE id = ?",
                { rs, _ -> rs.getObject("public_id", java.util.UUID::class.java) },
                internalId,
            ).firstOrNull()
            ?.let { SubscriptionId(it) }
}
