package com.aicrafthub.notification.application.service.notification

import com.aicrafthub.common.domain.event.PaymentConfirmedEvent
import com.aicrafthub.common.domain.event.ReviewCreatedEvent
import com.aicrafthub.common.domain.event.SubscriptionActivatedEvent
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionalEventListener

/**
 * 도메인 이벤트 수신 리스너.
 * AFTER_COMMIT 단계에서 이벤트를 수신한 뒤 NotificationEventProcessor에 위임한다.
 * Spring 프록시 한계로 @Async + @TransactionalEventListener를 같은 메서드에 선언 시
 * @Async가 무시될 수 있으므로, 수신(Listener)과 비동기 실행(Processor)을 분리한다.
 */
@Component
class NotificationEventListener(
    private val notificationEventProcessor: NotificationEventProcessor,
) {
    @TransactionalEventListener
    fun onPaymentConfirmed(event: PaymentConfirmedEvent) {
        notificationEventProcessor.handlePaymentConfirmed(event)
    }

    @TransactionalEventListener
    fun onSubscriptionActivated(event: SubscriptionActivatedEvent) {
        notificationEventProcessor.handleSubscriptionActivated(event)
    }

    @TransactionalEventListener
    fun onReviewCreated(event: ReviewCreatedEvent) {
        notificationEventProcessor.handleReviewCreated(event)
    }
}
