package com.aicrafthub.notification.application.service

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.notification.application.dto.shared.SendNotificationCommand
import com.aicrafthub.notification.application.port.outbound.devicetoken.PushNotificationPort
import com.aicrafthub.notification.application.port.outbound.notification.NotificationRepository
import com.aicrafthub.notification.application.port.outbound.notification.SseEmitterPort
import com.aicrafthub.notification.application.service.notification.NotificationService
import com.aicrafthub.notification.domain.exception.shared.NotificationNotFoundException
import com.aicrafthub.notification.domain.model.notification.Notification
import com.aicrafthub.notification.domain.model.notification.NotificationId
import com.aicrafthub.notification.domain.model.notification.NotificationType
import com.aicrafthub.notification.domain.model.shared.NotificationErrorCode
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
import org.junit.jupiter.api.assertThrows
import org.springframework.data.domain.PageImpl
import org.springframework.data.domain.PageRequest
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("NotificationService")
class NotificationServiceTest {
    private val notificationRepository = mockk<NotificationRepository>()
    private val sseEmitterPort = mockk<SseEmitterPort>()
    private val pushNotificationPort = mockk<PushNotificationPort>()
    private lateinit var service: NotificationService

    @BeforeEach
    fun setUp() {
        service = NotificationService(notificationRepository, sseEmitterPort, pushNotificationPort)
    }

    @Nested
    @DisplayName("알림 발송")
    inner class Send {
        @Test
        fun `should_createNotification_when_validRequest`() {
            val userId = UUID.randomUUID()
            val command = createTestCommand(userId)
            val notificationSlot = slot<Notification>()
            val savedNotification = createTestNotification(userId)

            every { notificationRepository.save(capture(notificationSlot)) } returns savedNotification
            every { sseEmitterPort.send(userId, any()) } just runs
            every { pushNotificationPort.sendToUser(userId, any(), any(), any()) } just runs

            val result = service.send(command)

            assertNotNull(result)
            assertEquals(userId, result.userId)
            assertEquals(NotificationType.PURCHASE_COMPLETE.name, result.type)
            verify { notificationRepository.save(any()) }
            verify { sseEmitterPort.send(userId, any()) }
            verify { pushNotificationPort.sendToUser(userId, any(), any(), any()) }
        }

        @Test
        fun `should_stillReturnResult_when_sseSendFails`() {
            val userId = UUID.randomUUID()
            val command = createTestCommand(userId)
            val savedNotification = createTestNotification(userId)

            every { notificationRepository.save(any()) } returns savedNotification
            every { sseEmitterPort.send(userId, any()) } throws RuntimeException("SSE 연결 끊김")
            every { pushNotificationPort.sendToUser(userId, any(), any(), any()) } just runs

            val result = service.send(command)

            assertNotNull(result)
            verify { notificationRepository.save(any()) }
        }
    }

    @Nested
    @DisplayName("알림 목록 조회")
    inner class GetByUserId {
        @Test
        fun `should_getNotifications_when_pagination`() {
            val userId = UUID.randomUUID()
            val notifications =
                listOf(
                    createTestNotification(userId),
                    createTestNotification(userId),
                )
            val page = PageImpl(notifications, PageRequest.of(0, 20), 2)
            every { notificationRepository.findByUserId(userId, any()) } returns page

            val result = service.getByUserId(userId, 0, 20)

            assertEquals(2, result.totalElements)
            assertEquals(2, result.content.size)
        }
    }

    @Nested
    @DisplayName("읽음 처리")
    inner class MarkAsRead {
        @Test
        fun `should_markRead_when_owner`() {
            val userId = UUID.randomUUID()
            val notificationId = UUID.randomUUID()
            val notification = createTestNotification(userId, notificationId)
            val readNotification = notification.markAsRead()

            every { notificationRepository.findById(NotificationId(notificationId)) } returns notification
            every { notificationRepository.save(any()) } returns readNotification

            service.markAsRead(notificationId, userId)

            verify { notificationRepository.save(any()) }
        }

        @Test
        fun `should_notSave_when_alreadyRead`() {
            val userId = UUID.randomUUID()
            val notificationId = UUID.randomUUID()
            val alreadyReadNotification =
                createTestNotification(userId, notificationId, readAt = Instant.now().minusSeconds(60))

            every { notificationRepository.findById(NotificationId(notificationId)) } returns alreadyReadNotification

            service.markAsRead(notificationId, userId)

            verify(exactly = 0) { notificationRepository.save(any()) }
        }

        @Test
        fun `should_throw_when_notificationNotFound`() {
            val userId = UUID.randomUUID()
            val notificationId = UUID.randomUUID()
            every { notificationRepository.findById(NotificationId(notificationId)) } returns null

            assertThrows<NotificationNotFoundException> {
                service.markAsRead(notificationId, userId)
            }
        }

        @Test
        fun `should_throw_when_notOwner`() {
            val ownerId = UUID.randomUUID()
            val otherUserId = UUID.randomUUID()
            val notificationId = UUID.randomUUID()
            val notification = createTestNotification(ownerId, notificationId)

            every { notificationRepository.findById(NotificationId(notificationId)) } returns notification

            val ex =
                assertThrows<BusinessException> {
                    service.markAsRead(notificationId, otherUserId)
                }
            assertEquals(NotificationErrorCode.NOTIFICATION_ACCESS_DENIED, ex.errorCode)
        }
    }

    @Nested
    @DisplayName("전체 읽음 처리")
    inner class MarkAllAsRead {
        @Test
        fun `should_markAllRead_when_owner`() {
            val userId = UUID.randomUUID()
            every { notificationRepository.markAllAsRead(userId) } just runs

            service.markAllAsRead(userId)

            verify { notificationRepository.markAllAsRead(userId) }
        }
    }

    @Nested
    @DisplayName("미읽음 개수 조회")
    inner class GetUnreadCount {
        @Test
        fun `should_getUnreadCount_when_requested`() {
            val userId = UUID.randomUUID()
            every { notificationRepository.countUnreadByUserId(userId) } returns 5L

            val count = service.getUnreadCount(userId)

            assertEquals(5L, count)
        }
    }

    private fun createTestCommand(userId: UUID): SendNotificationCommand =
        SendNotificationCommand(
            userId = userId,
            type = NotificationType.PURCHASE_COMPLETE,
            title = "구매 완료",
            message = "스킬 구매가 완료되었습니다.",
            referenceId = UUID.randomUUID().toString(),
            referenceType = "SKILL",
        )

    private fun createTestNotification(
        userId: UUID,
        notificationId: UUID = UUID.randomUUID(),
        readAt: Instant? = null,
    ): Notification {
        val now = Instant.now()
        return Notification(
            id = NotificationId(notificationId),
            internalId = 1L,
            userId = userId,
            type = NotificationType.PURCHASE_COMPLETE,
            title = "구매 완료",
            message = "스킬 구매가 완료되었습니다.",
            referenceId = UUID.randomUUID().toString(),
            referenceType = "SKILL",
            readAt = readAt,
            createdAt = now,
            updatedAt = now,
        )
    }
}
