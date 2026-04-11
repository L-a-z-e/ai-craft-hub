package com.aicrafthub.notification.domain.model.notification

import com.aicrafthub.common.domain.model.BaseEntity
import java.time.Instant
import java.util.UUID

/**
 * 알림 도메인 엔티티.
 * 불변 객체로 상태 변경 시 새 인스턴스를 반환한다.
 */
class Notification(
    id: NotificationId,
    val internalId: Long = 0L,
    val userId: UUID,
    val type: NotificationType,
    val title: String,
    val message: String,
    val referenceId: String? = null,
    val referenceType: String? = null,
    val actionUrl: String? = null,
    val readAt: Instant? = null,
    createdAt: Instant = Instant.now(),
    updatedAt: Instant = Instant.now(),
) : BaseEntity<NotificationId>(id, createdAt, updatedAt) {
    /** read_at IS NOT NULL 이면 읽음 */
    val isRead: Boolean get() = readAt != null

    /**
     * 알림을 읽음 처리한다.
     */
    fun markAsRead(): Notification =
        Notification(
            id = id,
            internalId = internalId,
            userId = userId,
            type = type,
            title = title,
            message = message,
            referenceId = referenceId,
            referenceType = referenceType,
            actionUrl = actionUrl,
            readAt = Instant.now(),
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )

    companion object {
        /**
         * 새 알림을 생성한다.
         */
        fun create(
            userId: UUID,
            type: NotificationType,
            title: String,
            message: String,
            referenceId: String? = null,
            referenceType: String? = null,
            actionUrl: String? = null,
        ): Notification =
            Notification(
                id = NotificationId.generate(),
                userId = userId,
                type = type,
                title = title,
                message = message,
                referenceId = referenceId,
                referenceType = referenceType,
                actionUrl = actionUrl,
            )
    }
}
