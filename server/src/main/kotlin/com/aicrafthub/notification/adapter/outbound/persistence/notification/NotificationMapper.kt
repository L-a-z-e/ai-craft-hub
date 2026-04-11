package com.aicrafthub.notification.adapter.outbound.persistence.notification

import com.aicrafthub.notification.domain.model.notification.Notification
import com.aicrafthub.notification.domain.model.notification.NotificationId
import com.aicrafthub.notification.domain.model.notification.NotificationType
import org.springframework.stereotype.Component
import java.util.UUID

/**
 * 알림 JPA 엔티티 ↔ 도메인 모델 변환.
 */
@Component
class NotificationMapper {
    /**
     * JPA 엔티티를 도메인 모델로 변환한다.
     * userPublicId는 Adapter에서 users.id(Long) → users.public_id(UUID) 조회 후 전달한다.
     */
    fun NotificationJpaEntity.toDomain(userPublicId: UUID): Notification =
        Notification(
            id = NotificationId(publicId),
            internalId = id,
            userId = userPublicId,
            type =
                runCatching {
                    NotificationType.valueOf(type)
                }.getOrElse { throw IllegalStateException("잘못된 알림 유형: $type") },
            title = title,
            message = message,
            referenceId = referenceId,
            referenceType = referenceType,
            actionUrl = actionUrl,
            readAt = readAt,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )

    /**
     * 도메인 모델을 JPA 엔티티로 변환한다.
     * userInternalId는 Adapter에서 users.public_id(UUID) → users.id(Long) 조회 후 전달한다.
     */
    fun Notification.toJpaEntity(userInternalId: Long): NotificationJpaEntity =
        NotificationJpaEntity(
            id = internalId,
            publicId = id.value,
            userId = userInternalId,
            type = type.name,
            title = title,
            message = message,
            referenceId = referenceId,
            referenceType = referenceType,
            actionUrl = actionUrl,
            readAt = readAt,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )
}
