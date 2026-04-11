package com.aicrafthub.subscription.application.service.subscription

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.subscription.application.dto.shared.SubscriptionResult
import com.aicrafthub.subscription.application.port.inbound.subscription.CancelSubscriptionUseCase
import com.aicrafthub.subscription.application.port.outbound.subscription.SubscriptionRepository
import com.aicrafthub.subscription.domain.model.shared.SubscriptionErrorCode
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional
class CancelSubscriptionService(
    private val subscriptionRepository: SubscriptionRepository,
) : CancelSubscriptionUseCase {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun cancel(userId: UUID): SubscriptionResult {
        val subscription =
            subscriptionRepository.findActiveByUserId(userId)
                ?: throw BusinessException(SubscriptionErrorCode.SUBSCRIPTION_NOT_FOUND)

        val cancelled = subscription.cancel()
        val saved = subscriptionRepository.save(cancelled)

        log.info(
            "action=cancelSubscription, userId={}, subscriptionId={}, accessUntil={}",
            userId,
            saved.id.value,
            saved.currentPeriodEnd,
        )

        return SubscriptionResult.from(saved)
    }
}
