package com.aicrafthub.notification.adapter.outbound.persistence.notification

import com.aicrafthub.notification.domain.model.notification.Notification
import com.aicrafthub.notification.domain.model.notification.NotificationId
import com.aicrafthub.notification.domain.model.notification.NotificationType
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("NotificationMapper Round-trip")
class NotificationMapperTest {
    private val mapper = NotificationMapper()

    @Test
    fun `should_preserveAllFields_when_roundTrip`() {
        val publicId = UUID.randomUUID()
        val userPublicId = UUID.randomUUID()
        val userInternalId = 20L
        val readAt = Instant.now().minusSeconds(300)
        val now = Instant.now()

        val original =
            Notification(
                id = NotificationId(publicId),
                internalId = 55L,
                userId = userPublicId,
                type = NotificationType.PURCHASE_COMPLETE,
                title = "스킬이 구매되었습니다",
                message = "GPT 프롬프트 최적화 스킬이 구매되었습니다.",
                referenceId = "skill-uuid-123",
                referenceType = "SKILL",
                actionUrl = "/skills/skill-uuid-123",
                readAt = readAt,
                createdAt = now,
                updatedAt = now,
            )

        // domain → entity (userInternalId 주입)
        val entity = with(mapper) { original.toJpaEntity(userInternalId = userInternalId) }

        // entity → domain (userPublicId 주입)
        val result = with(mapper) { entity.toDomain(userPublicId = userPublicId) }

        assertEquals(original.id, result.id)
        assertEquals(original.internalId, result.internalId)
        assertEquals(original.userId, result.userId)
        assertEquals(original.type, result.type)
        assertEquals(original.title, result.title)
        assertEquals(original.message, result.message)
        assertEquals(original.referenceId, result.referenceId)
        assertEquals(original.referenceType, result.referenceType)
        assertEquals(original.actionUrl, result.actionUrl)
        assertEquals(original.readAt, result.readAt)
        assertEquals(original.createdAt, result.createdAt)
        assertEquals(original.updatedAt, result.updatedAt)
    }

    @Test
    fun `should_preserveFields_when_nullOptionals`() {
        val publicId = UUID.randomUUID()
        val userPublicId = UUID.randomUUID()
        val now = Instant.now()

        val original =
            Notification(
                id = NotificationId(publicId),
                internalId = 1L,
                userId = userPublicId,
                type = NotificationType.SYSTEM,
                title = "시스템 알림",
                message = "서비스 공지사항입니다.",
                referenceId = null,
                referenceType = null,
                actionUrl = null,
                readAt = null,
                createdAt = now,
                updatedAt = now,
            )

        val entity = with(mapper) { original.toJpaEntity(userInternalId = 1L) }
        val result = with(mapper) { entity.toDomain(userPublicId = userPublicId) }

        assertEquals(original.id, result.id)
        assertEquals(original.referenceId, result.referenceId)
        assertEquals(original.referenceType, result.referenceType)
        assertEquals(original.actionUrl, result.actionUrl)
        assertEquals(original.readAt, result.readAt)
    }
}
