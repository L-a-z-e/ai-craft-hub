package com.aicrafthub.notification.application.service.notification

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.notification.application.dto.shared.NotificationResult
import com.aicrafthub.notification.application.dto.shared.SendNotificationCommand
import com.aicrafthub.notification.application.port.inbound.notification.GetNotificationsUseCase
import com.aicrafthub.notification.application.port.inbound.notification.MarkNotificationReadUseCase
import com.aicrafthub.notification.application.port.inbound.notification.SendNotificationUseCase
import com.aicrafthub.notification.application.port.outbound.devicetoken.PushNotificationPort
import com.aicrafthub.notification.application.port.outbound.notification.NotificationRepository
import com.aicrafthub.notification.application.port.outbound.notification.SseEmitterPort
import com.aicrafthub.notification.domain.exception.shared.NotificationNotFoundException
import com.aicrafthub.notification.domain.model.notification.Notification
import com.aicrafthub.notification.domain.model.notification.NotificationId
import com.aicrafthub.notification.domain.model.shared.NotificationErrorCode
import org.slf4j.LoggerFactory
import org.springframework.data.domain.Page
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * 알림 관리 서비스.
 */
@Service
@Transactional
class NotificationService(
    private val notificationRepository: NotificationRepository,
    private val sseEmitterPort: SseEmitterPort,
    private val pushNotificationPort: PushNotificationPort,
) : SendNotificationUseCase,
    GetNotificationsUseCase,
    MarkNotificationReadUseCase {
    private val log = LoggerFactory.getLogger(javaClass)

    override fun send(command: SendNotificationCommand): NotificationResult {
        val notification =
            Notification.create(
                userId = command.userId,
                type = command.type,
                title = command.title,
                message = command.message,
                referenceId = command.referenceId,
                referenceType = command.referenceType,
                actionUrl = command.actionUrl,
            )
        val saved = notificationRepository.save(notification)
        val result = NotificationResult.from(saved)

        // SSE 실시간 전송 (best-effort)
        try {
            sseEmitterPort.send(command.userId, result)
        } catch (e: Exception) {
            log.warn("action=sse_send_failed, userId={}", command.userId, e)
        }

        // 푸시 알림 전송 (best-effort, fire-and-forget — 에러 처리는 adapter 내부에서 완결)
        val pushData =
            buildMap {
                command.referenceId?.let { put("referenceId", it.toString()) }
                command.referenceType?.let { put("referenceType", it) }
            }
        pushNotificationPort.sendToUser(
            userId = command.userId,
            title = command.title,
            message = command.message,
            data = pushData,
        )

        log.info("action=notification_sent, userId={}, type={}", command.userId, command.type)
        return result
    }

    @Transactional(readOnly = true)
    override fun getByUserId(
        userId: UUID,
        page: Int,
        size: Int,
    ): Page<NotificationResult> {
        val pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        return notificationRepository
            .findByUserId(userId, pageable)
            .map { NotificationResult.from(it) }
    }

    @Transactional(readOnly = true)
    override fun getUnreadCount(userId: UUID): Long = notificationRepository.countUnreadByUserId(userId)

    override fun markAsRead(
        notificationId: UUID,
        userId: UUID,
    ) {
        val notification =
            notificationRepository.findById(NotificationId(notificationId))
                ?: throw NotificationNotFoundException(notificationId)

        if (notification.userId != userId) {
            throw BusinessException(NotificationErrorCode.NOTIFICATION_ACCESS_DENIED)
        }

        if (!notification.isRead) {
            notificationRepository.save(notification.markAsRead())
        }
    }

    override fun markAllAsRead(userId: UUID) {
        notificationRepository.markAllAsRead(userId)
    }
}
