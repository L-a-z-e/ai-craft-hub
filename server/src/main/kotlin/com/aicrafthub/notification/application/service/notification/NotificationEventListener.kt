package com.aicrafthub.notification.application.service.notification

import com.aicrafthub.common.domain.event.PaymentConfirmedEvent
import com.aicrafthub.common.domain.event.ReviewCreatedEvent
import com.aicrafthub.common.domain.event.SubscriptionActivatedEvent
import com.aicrafthub.notification.application.dto.shared.SendNotificationCommand
import com.aicrafthub.notification.application.port.inbound.notification.SendNotificationUseCase
import com.aicrafthub.notification.application.port.outbound.EmailSenderPort
import com.aicrafthub.notification.application.port.outbound.UserInfoPort
import com.aicrafthub.notification.domain.model.notification.NotificationType
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Component
import org.springframework.transaction.event.TransactionalEventListener

/**
 * 도메인 이벤트를 수신하여 알림을 생성하고 이메일을 발송하는 리스너.
 * AFTER_COMMIT 단계에서 실행되어 발행 측 트랜잭션 커밋 후에만 동작한다.
 */
@Component
class NotificationEventListener(
    private val sendNotificationUseCase: SendNotificationUseCase,
    private val emailSenderPort: EmailSenderPort,
    private val userInfoPort: UserInfoPort,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Async("notificationTaskExecutor")
    @TransactionalEventListener
    fun handlePaymentConfirmed(event: PaymentConfirmedEvent) {
        log.info("action=payment_notification, transactionId={}", event.transactionId)

        // 구매자 인앱 알림
        try {
            sendNotificationUseCase.send(
                SendNotificationCommand(
                    userId = event.buyerId,
                    type = NotificationType.PURCHASE_COMPLETE,
                    title = "구매 완료",
                    message = "\"${event.skillTitle}\" 스킬 구매가 완료되었습니다.",
                    referenceId = event.transactionId.toString(),
                    referenceType = "TRANSACTION",
                ),
            )
        } catch (e: Exception) {
            log.error("action=buyer_notification_failed, buyerId={}", event.buyerId, e)
        }

        // 구매자 이메일
        val buyerInfo = userInfoPort.getEmailAndNickname(event.buyerId)
        if (buyerInfo?.email != null) {
            try {
                emailSenderPort.sendPurchaseConfirmation(
                    to = buyerInfo.email,
                    nickname = buyerInfo.nickname,
                    skillTitle = event.skillTitle,
                    amount = event.amount,
                )
            } catch (e: Exception) {
                log.error("action=email_send_failed, type=purchase, buyerId={}", event.buyerId, e)
            }
        }

        // 판매자 인앱 알림
        val sellerId = event.sellerId
        if (sellerId != null) {
            try {
                sendNotificationUseCase.send(
                    SendNotificationCommand(
                        userId = sellerId,
                        type = NotificationType.PURCHASE_COMPLETE,
                        title = "판매 완료",
                        message = "\"${event.skillTitle}\" 스킬이 판매되었습니다.",
                        referenceId = event.transactionId.toString(),
                        referenceType = "TRANSACTION",
                    ),
                )
            } catch (e: Exception) {
                log.error("action=seller_notification_failed, sellerId={}", sellerId, e)
            }
        }
    }

    @Async("notificationTaskExecutor")
    @TransactionalEventListener
    fun handleSubscriptionActivated(event: SubscriptionActivatedEvent) {
        log.info("action=subscription_notification, userId={}, subscriptionId={}", event.userId, event.subscriptionId)

        try {
            sendNotificationUseCase.send(
                SendNotificationCommand(
                    userId = event.userId,
                    type = NotificationType.SUBSCRIPTION_ACTIVATED,
                    title = "Pro 구독 시작",
                    message = "Pro 구독이 활성화되었습니다. ${event.periodEnd.toString().take(10)}까지 이용 가능합니다.",
                    referenceId = event.subscriptionId.toString(),
                    referenceType = "SUBSCRIPTION",
                ),
            )
        } catch (e: Exception) {
            log.error("action=subscription_notification_failed, userId={}", event.userId, e)
        }
    }

    @Async("notificationTaskExecutor")
    @TransactionalEventListener
    fun handleReviewCreated(event: ReviewCreatedEvent) {
        log.info("action=review_notification, reviewId={}", event.reviewId)

        // 스킬 작성자에게 인앱 알림
        try {
            sendNotificationUseCase.send(
                SendNotificationCommand(
                    userId = event.skillAuthorId,
                    type = NotificationType.REVIEW_RECEIVED,
                    title = "새 리뷰",
                    message = "${event.reviewerNickname}님이 \"${event.skillTitle}\"에 리뷰를 남겼습니다. (${event.rating}점)",
                    referenceId = event.reviewId.toString(),
                    referenceType = "REVIEW",
                ),
            )
        } catch (e: Exception) {
            log.error("action=author_notification_failed, authorId={}", event.skillAuthorId, e)
        }

        // 스킬 작성자 이메일
        val authorInfo = userInfoPort.getEmailAndNickname(event.skillAuthorId)
        if (authorInfo?.email != null) {
            try {
                emailSenderPort.sendReviewNotification(
                    to = authorInfo.email,
                    nickname = authorInfo.nickname,
                    skillTitle = event.skillTitle,
                    reviewerName = event.reviewerNickname,
                    rating = event.rating,
                )
            } catch (e: Exception) {
                log.error("action=email_send_failed, type=review, authorId={}", event.skillAuthorId, e)
            }
        }
    }
}
