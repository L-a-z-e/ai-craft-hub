package com.aicrafthub.subscription.application.service

import com.aicrafthub.subscription.application.dto.shared.SubscriptionResult
import com.aicrafthub.subscription.application.port.inbound.GetSubscriptionUseCase
import com.aicrafthub.subscription.application.port.outbound.SubscriptionPaymentLogRepository
import com.aicrafthub.subscription.application.port.outbound.SubscriptionRepository
import com.aicrafthub.subscription.domain.model.SubscriptionPaymentLog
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
