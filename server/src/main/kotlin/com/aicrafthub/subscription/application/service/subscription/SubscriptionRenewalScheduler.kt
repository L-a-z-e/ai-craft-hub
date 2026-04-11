package com.aicrafthub.subscription.application.service.subscription

import com.aicrafthub.common.domain.event.SubscriptionActivatedEvent
import com.aicrafthub.common.domain.event.SubscriptionExpiredEvent
import com.aicrafthub.subscription.application.port.outbound.UserTierPort
import com.aicrafthub.subscription.application.port.outbound.subscription.BillingPort
import com.aicrafthub.subscription.application.port.outbound.subscription.SubscriptionPaymentLogRepository
import com.aicrafthub.subscription.application.port.outbound.subscription.SubscriptionRepository
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionPaymentLog
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionPlan
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.scheduling.annotation.Scheduled
import org.springframework.stereotype.Component
import org.springframework.transaction.annotation.Transactional
import java.time.Instant
import java.util.UUID

/**
 * 구독 자동 갱신 스케줄러.
 * 매시간 정각에 갱신 대상 구독을 찾아 결제를 시도한다.
 */
@Component
class SubscriptionRenewalScheduler(
    private val subscriptionRepository: SubscriptionRepository,
    private val billingPort: BillingPort,
    private val paymentLogRepository: SubscriptionPaymentLogRepository,
    private val userTierPort: UserTierPort,
    private val eventPublisher: ApplicationEventPublisher,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Scheduled(cron = "0 0 * * * *")
    @Transactional
    fun renewDueSubscriptions() {
        val now = Instant.now()
        val dueSubscriptions = subscriptionRepository.findDueForRenewal(now)

        if (dueSubscriptions.isEmpty()) return
        log.info("action=renewalCheck, dueCount={}", dueSubscriptions.size)

        for (subscription in dueSubscriptions) {
            try {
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
                    val pastDue = subscription.markPastDue()
                    subscriptionRepository.save(pastDue)
                    paymentLogRepository.save(
                        SubscriptionPaymentLog.failure(
                            subscriptionId = subscription.id,
                            pgOrderId = orderId,
                            amount = SubscriptionPlan.MONTHLY_PRICE,
                            reason = result.failureMessage ?: "결제 실패",
                        ),
                    )
                    userTierPort.updateTier(subscription.userId, "FREE")
                    eventPublisher.publishEvent(
                        SubscriptionExpiredEvent(
                            userId = subscription.userId,
                            subscriptionId = subscription.id.value,
                        ),
                    )
                    log.warn("action=renewFailed, subscriptionId={}", subscription.id.value)
                }
            } catch (e: Exception) {
                log.error("action=renewError, subscriptionId={}, error={}", subscription.id.value, e.message)
            }
        }

        // 취소된 구독 중 기간 만료된 것 처리
        val expiredCancelled = subscriptionRepository.findExpiredCancelled(now)
        for (subscription in expiredCancelled) {
            try {
                val expired = subscription.expire()
                subscriptionRepository.save(expired)
                userTierPort.updateTier(subscription.userId, "FREE")
                eventPublisher.publishEvent(
                    SubscriptionExpiredEvent(
                        userId = subscription.userId,
                        subscriptionId = subscription.id.value,
                    ),
                )
                log.info("action=cancelledExpired, subscriptionId={}", subscription.id.value)
            } catch (e: Exception) {
                log.error("action=cancelledExpireError, subscriptionId={}, error={}", subscription.id.value, e.message)
            }
        }
    }
}
