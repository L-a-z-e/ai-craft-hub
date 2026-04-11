package com.aicrafthub.subscription.application.service.subscription

import com.aicrafthub.subscription.application.dto.shared.SubscriptionResult
import com.aicrafthub.subscription.application.port.inbound.subscription.GetSubscriptionUseCase
import com.aicrafthub.subscription.application.port.outbound.subscription.SubscriptionPaymentLogRepository
import com.aicrafthub.subscription.application.port.outbound.subscription.SubscriptionRepository
import com.aicrafthub.subscription.domain.model.subscription.SubscriptionPaymentLog
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional(readOnly = true)
class GetSubscriptionService(
    private val subscriptionRepository: SubscriptionRepository,
    private val paymentLogRepository: SubscriptionPaymentLogRepository,
) : GetSubscriptionUseCase {
    override fun getByUserId(userId: UUID): SubscriptionResult? =
        subscriptionRepository.findByUserId(userId)?.let { SubscriptionResult.from(it) }

    override fun getPaymentLogs(userId: UUID): List<SubscriptionPaymentLog> {
        val subscription = subscriptionRepository.findByUserId(userId) ?: return emptyList()
        return paymentLogRepository.findBySubscriptionId(subscription.id)
    }
}
