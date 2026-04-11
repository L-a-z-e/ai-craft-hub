package com.aicrafthub.notification.domain.model.notification

import java.util.UUID

/**
 * 알림 식별자. UUID 기반.
 */
@JvmInline
value class NotificationId(
    val value: UUID,
) {
    companion object {
        fun generate(): NotificationId = NotificationId(UUID.randomUUID())

        fun from(value: String): NotificationId = NotificationId(UUID.fromString(value))
    }

    override fun toString(): String = value.toString()
}
