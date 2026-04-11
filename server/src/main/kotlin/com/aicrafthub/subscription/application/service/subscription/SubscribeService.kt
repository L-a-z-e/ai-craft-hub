package com.aicrafthub.subscription.application.service.subscription

import com.aicrafthub.common.domain.event.SubscriptionActivatedEvent
import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.subscription.application.dto.shared.SubscribeCommand
import com.aicrafthub.subscription.application.dto.shared.SubscriptionResult
import com.aicrafthub.subscription.application.port.inbound.subscription.SubscribeUseCase
import com.aicrafthub.subscription.application.port.outbound.UserTierPort
import com.aicrafthub.subscription.application.port.outbound.subscription.BillingPort
import com.aicrafthub.subscription.application.port.outbound.subscription.SubscriptionPaymentLogRepository
import com.aicrafthub.subscription.application.port.outbound.subscription.SubscriptionRepository
import com.aicrafthub.subscription.domain.model.shared.SubscriptionErrorCode
import com.aicrafthub.subscription.domain.model.subscription.Subscription
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionPaymentLog
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionPlan
import org.slf4j.LoggerFactory
import org.springframework.context.ApplicationEventPublisher
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class SubscribeService(
    private val billingPort: BillingPort,
    private val subscriptionRepository: SubscriptionRepository,
    private val paymentLogRepository: SubscriptionPaymentLogRepository,
    private val userTierPort: UserTierPort,
    private val eventPublisher: ApplicationEventPublisher,
) : SubscribeUseCase {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun subscribe(
        command: SubscribeCommand,
        userId: UUID,
    ): SubscriptionResult {
        // 기존 활성 구독 확인
        val existing = subscriptionRepository.findActiveByUserId(userId)
        if (existing != null) {
            throw BusinessException(SubscriptionErrorCode.SUBSCRIPTION_ALREADY_ACTIVE)
        }

        // 빌링키 발급
        val billingKeyResult = billingPort.issueBillingKey(command.authKey, command.customerKey)
        if (!billingKeyResult.success) {
            throw BusinessException(SubscriptionErrorCode.BILLING_KEY_ISSUANCE_FAILED)
        }

        // 첫 결제
        val orderId = "SUB-${UUID.randomUUID().toString().take(12)}"
        val chargeResult =
            billingPort.chargeBilling(
                billingKey = billingKeyResult.billingKey,
                orderId = orderId,
                amount = SubscriptionPlan.MONTHLY_PRICE,
                orderName = SubscriptionPlan.ORDER_NAME,
            )

        // 결제 실패 시 구독 생성하지 않음
        if (!chargeResult.success) {
            throw BusinessException(SubscriptionErrorCode.BILLING_CHARGE_FAILED)
        }

        // 결제 성공 후 구독 생성
        val subscription = Subscription.create(userId, billingKeyResult.billingKey)
        val saved = subscriptionRepository.save(subscription)

        // 결제 로그 기록
        paymentLogRepository.save(
            SubscriptionPaymentLog.success(
                subscriptionId = saved.id,
                pgOrderId = orderId,
                amount = SubscriptionPlan.MONTHLY_PRICE,
                paymentKey = chargeResult.paymentKey,
            ),
        )

        // 사용자 티어 업그레이드
        userTierPort.updateTier(userId, "PRO")

        // 이벤트 발행
        eventPublisher.publishEvent(
            SubscriptionActivatedEvent(
                userId = userId,
                subscriptionId = saved.id.value,
                plan = saved.planType,
                periodEnd = saved.currentPeriodEnd,
            ),
        )

        log.info("action=subscribe, userId={}, subscriptionId={}", userId, saved.id.value)
        return SubscriptionResult.from(saved)
    }
}
