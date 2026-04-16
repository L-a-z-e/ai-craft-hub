package com.aicrafthub.notification.application.service

import com.aicrafthub.common.domain.event.PaymentConfirmedEvent
import com.aicrafthub.common.domain.event.ReviewCreatedEvent
import com.aicrafthub.common.domain.event.SubscriptionActivatedEvent
import com.aicrafthub.notification.application.dto.shared.NotificationResult
import com.aicrafthub.notification.application.dto.shared.SendNotificationCommand
import com.aicrafthub.notification.application.port.inbound.notification.SendNotificationUseCase
import com.aicrafthub.notification.application.port.outbound.EmailSenderPort
import com.aicrafthub.notification.application.port.outbound.UserEmailInfo
import com.aicrafthub.notification.application.port.outbound.UserInfoPort
import com.aicrafthub.notification.application.service.notification.NotificationEventProcessor
import com.aicrafthub.notification.domain.model.notification.NotificationType
import io.mockk.every
import io.mockk.just
import io.mockk.mockk
import io.mockk.runs
import io.mockk.slot
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.Assertions.assertNotNull
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("NotificationEventProcessor")
class NotificationEventProcessorTest {
    private val sendNotificationUseCase = mockk<SendNotificationUseCase>()
    private val emailSenderPort = mockk<EmailSenderPort>()
    private val userInfoPort = mockk<UserInfoPort>()
    private lateinit var processor: NotificationEventProcessor

    @BeforeEach
    fun setUp() {
        processor = NotificationEventProcessor(sendNotificationUseCase, emailSenderPort, userInfoPort)
    }

    private fun stubSendNotification(): NotificationResult =
        NotificationResult(
            id = UUID.randomUUID(),
            userId = UUID.randomUUID(),
            type = NotificationType.PURCHASE_COMPLETE.name,
            title = "테스트",
            message = "테스트 메시지",
            referenceId = null,
            referenceType = null,
            actionUrl = null,
            isRead = false,
            readAt = null,
            createdAt = Instant.now(),
        )

    @Nested
    @DisplayName("결제 확인 이벤트 처리")
    inner class HandlePaymentConfirmed {
        @Test
        fun `should_sendBuyerNotificationAndEmail_when_paymentConfirmed`() {
            val buyerId = UUID.randomUUID()
            val sellerId = UUID.randomUUID()
            val event =
                PaymentConfirmedEvent(
                    transactionId = UUID.randomUUID(),
                    buyerId = buyerId,
                    sellerId = sellerId,
                    skillId = UUID.randomUUID(),
                    skillTitle = "테스트 스킬",
                    amount = BigDecimal("10000"),
                )
            val capturedCommands = mutableListOf<SendNotificationCommand>()

            every { sendNotificationUseCase.send(capture(capturedCommands)) } returns stubSendNotification()
            every {
                userInfoPort.getEmailAndNickname(buyerId)
            } returns UserEmailInfo(email = "buyer@example.com", nickname = "buyer")
            every {
                emailSenderPort.sendPurchaseConfirmation(any(), any(), any(), any())
            } just runs

            processor.handlePaymentConfirmed(event)

            // 구매자 인앱 알림 발송 검증
            val buyerNotification = capturedCommands.find { it.userId == buyerId }
            assertNotNull(buyerNotification)
            assertEquals(NotificationType.PURCHASE_COMPLETE, buyerNotification?.type)
            verify(atLeast = 2) { sendNotificationUseCase.send(any()) }
            verify {
                emailSenderPort.sendPurchaseConfirmation(
                    "buyer@example.com",
                    "buyer",
                    "테스트 스킬",
                    BigDecimal("10000"),
                )
            }
        }

        @Test
        fun `should_sendSellerNotification_when_sellerExists`() {
            val buyerId = UUID.randomUUID()
            val sellerId = UUID.randomUUID()
            val event =
                PaymentConfirmedEvent(
                    transactionId = UUID.randomUUID(),
                    buyerId = buyerId,
                    sellerId = sellerId,
                    skillId = UUID.randomUUID(),
                    skillTitle = "판매 스킬",
                    amount = BigDecimal("5000"),
                )
            val commands = mutableListOf<SendNotificationCommand>()

            every { sendNotificationUseCase.send(capture(commands)) } returns stubSendNotification()
            every { userInfoPort.getEmailAndNickname(buyerId) } returns null
            // sellerId에 대한 getEmailAndNickname은 호출되지 않음

            processor.handlePaymentConfirmed(event)

            // 구매자 + 판매자 알림 총 2회
            verify(exactly = 2) { sendNotificationUseCase.send(any()) }
            val sellerNotification = commands.find { it.userId == sellerId }
            assertEquals(sellerId, sellerNotification?.userId)
        }

        @Test
        fun `should_continueWithoutEmail_when_buyerEmailIsNull`() {
            val buyerId = UUID.randomUUID()
            val event =
                PaymentConfirmedEvent(
                    transactionId = UUID.randomUUID(),
                    buyerId = buyerId,
                    sellerId = null,
                    skillId = UUID.randomUUID(),
                    skillTitle = "무료 스킬",
                    amount = BigDecimal.ZERO,
                )

            every { sendNotificationUseCase.send(any()) } returns stubSendNotification()
            every { userInfoPort.getEmailAndNickname(buyerId) } returns null

            // 예외 없이 정상 완료
            processor.handlePaymentConfirmed(event)

            verify(exactly = 1) { sendNotificationUseCase.send(any()) }
            verify(exactly = 0) { emailSenderPort.sendPurchaseConfirmation(any(), any(), any(), any()) }
        }
    }

    @Nested
    @DisplayName("구독 활성화 이벤트 처리")
    inner class HandleSubscriptionActivated {
        @Test
        fun `should_sendSubscriptionNotification_when_subscriptionActivated`() {
            val userId = UUID.randomUUID()
            val periodEnd = Instant.now().plusSeconds(30 * 24 * 3600L)
            val event =
                SubscriptionActivatedEvent(
                    userId = userId,
                    subscriptionId = UUID.randomUUID(),
                    plan = "PRO",
                    periodEnd = periodEnd,
                )
            val commandSlot = slot<SendNotificationCommand>()

            every { sendNotificationUseCase.send(capture(commandSlot)) } returns stubSendNotification()

            processor.handleSubscriptionActivated(event)

            assertEquals(userId, commandSlot.captured.userId)
            assertEquals(NotificationType.SUBSCRIPTION_ACTIVATED, commandSlot.captured.type)
            verify(exactly = 1) { sendNotificationUseCase.send(any()) }
        }
    }

    @Nested
    @DisplayName("리뷰 작성 이벤트 처리")
    inner class HandleReviewCreated {
        @Test
        fun `should_sendReviewNotificationAndEmail_when_reviewCreated`() {
            val skillAuthorId = UUID.randomUUID()
            val event =
                ReviewCreatedEvent(
                    reviewId = UUID.randomUUID(),
                    skillId = UUID.randomUUID(),
                    skillAuthorId = skillAuthorId,
                    reviewerId = UUID.randomUUID(),
                    reviewerNickname = "reviewer",
                    skillTitle = "리뷰 대상 스킬",
                    rating = 5,
                )
            val commandSlot = slot<SendNotificationCommand>()

            every { sendNotificationUseCase.send(capture(commandSlot)) } returns stubSendNotification()
            every {
                userInfoPort.getEmailAndNickname(skillAuthorId)
            } returns UserEmailInfo(email = "author@example.com", nickname = "author")
            every {
                emailSenderPort.sendReviewNotification(any(), any(), any(), any(), any())
            } just runs

            processor.handleReviewCreated(event)

            assertEquals(skillAuthorId, commandSlot.captured.userId)
            assertEquals(NotificationType.REVIEW_RECEIVED, commandSlot.captured.type)
            verify {
                emailSenderPort.sendReviewNotification(
                    "author@example.com",
                    "author",
                    "리뷰 대상 스킬",
                    "reviewer",
                    5,
                )
            }
        }
    }
}
