package com.aicrafthub.notification.adapter.outbound.persistence

import com.aicrafthub.notification.domain.model.Notification
import com.aicrafthub.notification.domain.model.NotificationId
import com.aicrafthub.notification.domain.model.NotificationType

/**
 * JPA 엔티티를 도메인 모델로 변환한다.
 */
fun NotificationJpaEntity.toDomain(): Notification =
    Notification(
        id = NotificationId(id),
        userId = userId,
        type =
            runCatching {
                NotificationType.valueOf(type)
            }.getOrElse { throw IllegalStateException("잘못된 알림 유형: $type") },
        title = title,
        message = message,
        referenceId = referenceId,
        referenceType = referenceType,
        isRead = isRead,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

/**
 * 도메인 모델을 JPA 엔티티로 변환한다.
 */
fun Notification.toJpaEntity(): NotificationJpaEntity =
    NotificationJpaEntity(
        id = id.value,
        userId = userId,
        type = type.name,
        title = title,
        message = message,
        referenceId = referenceId,
        referenceType = referenceType,
        isRead = isRead,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
