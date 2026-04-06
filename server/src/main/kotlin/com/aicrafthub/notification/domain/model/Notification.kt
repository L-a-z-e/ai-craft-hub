package com.aicrafthub.notification.domain.model

import com.aicrafthub.common.domain.model.BaseEntity
import java.time.Instant
import java.util.UUID

/**
 * 알림 도메인 엔티티.
 * 불변 객체로 상태 변경 시 새 인스턴스를 반환한다.
 * userId는 UUID 타입으로 auth 모듈 의존을 방지한다.
 */
class Notification(
    id: NotificationId,
    val userId: UUID,
    val type: NotificationType,
    val title: String,
    val message: String,
    val referenceId: UUID? = null,
    val referenceType: String? = null,
    val isRead: Boolean = false,
    createdAt: Instant = Instant.now(),
    updatedAt: Instant = Instant.now(),
) : BaseEntity<NotificationId>(id, createdAt, updatedAt) {
    /**
     * 알림을 읽음 처리한다.
     */
    fun markAsRead(): Notification =
        Notification(
            id = id,
            userId = userId,
            type = type,
            title = title,
            message = message,
            referenceId = referenceId,
            referenceType = referenceType,
            isRead = true,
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
            referenceId: UUID? = null,
            referenceType: String? = null,
        ): Notification =
            Notification(
                id = NotificationId.generate(),
                userId = userId,
                type = type,
                title = title,
                message = message,
                referenceId = referenceId,
                referenceType = referenceType,
            )
    }
}
