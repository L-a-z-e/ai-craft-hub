package com.aicrafthub.subscription.application.service.subscription

import com.aicrafthub.common.domain.event.SubscriptionActivatedEvent
import com.aicrafthub.common.domain.event.SubscriptionExpiredEvent
import com.aicrafthub.subscription.application.port.outbound.subscription.BillingChargeResult
import com.aicrafthub.subscription.application.port.outbound.subscription.BillingPort
import com.aicrafthub.subscription.application.port.outbound.subscription.SubscriptionPaymentLogRepository
import com.aicrafthub.subscription.application.port.outbound.subscription.SubscriptionRepository
import com.aicrafthub.subscription.domain.model.subscription.Subscription
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionPaymentLog
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionPlan
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Propagation
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

/**
 * 구독 갱신 단건 처리기.
 * REQUIRES_NEW 전파로 각 구독 갱신을 독립 트랜잭션에서 실행한다.
 * 스케줄러에서 self-invocation 없이 프록시를 통해 호출되어야 한다.
 */
@Component
class SubscriptionRenewalProcessor(
    private val subscriptionRepository: SubscriptionRepository,
    private val billingPort: BillingPort,
    private val paymentLogRepository: SubscriptionPaymentLogRepository,
    private val eventPublisher: ApplicationEventPublisher,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    /**
     * 단건 구독 갱신을 처리한다.
     * REQUIRES_NEW: 호출 측 트랜잭션과 독립 실행 — 실패 시 해당 구독만 롤백.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    fun renewSingle(subscription: Subscription) {
        val now = Instant.now()
        val orderId = "SUB-RENEW-${UUID.randomUUID().toString().take(8)}"

        val result =
            billingPort.chargeBilling(
                billingKey = subscription.billingKey,
                orderId = orderId,
                amount = SubscriptionPlan.MONTHLY_PRICE,
                orderName = SubscriptionPlan.ORDER_NAME,
            )

        if (result.success) {
            val renewed = subscription.renew()
            subscriptionRepository.save(renewed)
            paymentLogRepository.save(
                SubscriptionPaymentLog.success(
                    subscriptionId = subscription.id,
                    pgOrderId = orderId,
                    amount = SubscriptionPlan.MONTHLY_PRICE,
                    paymentKey = result.paymentKey,
                ),
            )
            eventPublisher.publishEvent(
                SubscriptionActivatedEvent(
                    userId = subscription.userId,
                    subscriptionId = subscription.id.value,
                    plan = subscription.planType,
                    periodEnd = renewed.currentPeriodEnd,
                ),
            )
            log.info("action=renewSuccess, subscriptionId={}", subscription.id.value)
        } else {
            handleFailure(subscription, orderId, now, result)
        }
    }

    /**
     * 취소된 구독 중 기간 만료된 것을 처리한다.
     * REQUIRES_NEW: 각 구독 만료를 독립 트랜잭션에서 실행.
     */
    @Transactional(propagation = Propagation.REQUIRES_NEW)
    fun expireCancelled(subscription: Subscription) {
        val expired = subscription.expire()
        subscriptionRepository.save(expired)
        eventPublisher.publishEvent(
            SubscriptionExpiredEvent(
                userId = subscription.userId,
                subscriptionId = subscription.id.value,
            ),
        )
        log.info("action=cancelledExpired, subscriptionId={}", subscription.id.value)
    }

    /**
     * 결제 실패 처리: retryCount에 따라 재시도 예약 또는 만료 처리.
     */
    private fun handleFailure(
        subscription: Subscription,
        orderId: String,
        now: Instant,
        result: BillingChargeResult,
    ) {
        paymentLogRepository.save(
            SubscriptionPaymentLog.failure(
                subscriptionId = subscription.id,
                pgOrderId = orderId,
                amount = SubscriptionPlan.MONTHLY_PRICE,
                reason = result.failureMessage ?: "결제 실패",
            ),
        )

        if (subscription.retryCount < Subscription.MAX_RETRY_COUNT) {
            val markedRetry = subscription.markRetry(now)
            subscriptionRepository.save(markedRetry)
            log.warn(
                "action=renewFailed_retry, subscriptionId={}, retryCount={}",
                subscription.id.value,
                markedRetry.retryCount,
            )
        } else {
            val expired = subscription.markExpired()
            subscriptionRepository.save(expired)
            eventPublisher.publishEvent(
                SubscriptionExpiredEvent(
                    userId = subscription.userId,
                    subscriptionId = subscription.id.value,
                ),
            )
            log.warn(
                "action=renewFailed_maxRetry, subscriptionId={} — 구독 만료 처리",
                subscription.id.value,
            )
        }
    }
}
