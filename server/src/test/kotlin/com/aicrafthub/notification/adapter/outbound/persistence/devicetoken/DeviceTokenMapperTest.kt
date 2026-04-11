package com.aicrafthub.notification.adapter.outbound.persistence.devicetoken

import com.aicrafthub.notification.domain.model.devicetoken.DevicePlatform
import com.aicrafthub.notification.domain.model.devicetoken.DeviceToken
import com.aicrafthub.notification.domain.model.devicetoken.DeviceTokenId
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("DeviceTokenMapper Round-trip")
class DeviceTokenMapperTest {
    private val mapper = DeviceTokenMapper()

    @Test
    fun `should_preserveAllFields_when_roundTrip`() {
        val internalId = 30L
        val userPublicId = UUID.randomUUID()
        val userInternalId = 21L
        val now = Instant.now()

        val original =
            DeviceToken(
                id = DeviceTokenId(internalId),
                userId = userPublicId,
                token = "ExponentPushToken[xxxxxxxxxxxxxxxxxxxxxx]",
                platform = DevicePlatform.IOS,
                createdAt = now,
                updatedAt = now,
            )

        // domain → entity (userInternalId 주입)
        val entity = with(mapper) { original.toJpaEntity(userInternalId = userInternalId) }

        // entity → domain (userPublicId 주입)
        val result = with(mapper) { entity.toDomain(userPublicId = userPublicId) }

        assertEquals(original.id, result.id)
        assertEquals(original.userId, result.userId)
        assertEquals(original.token, result.token)
        assertEquals(original.platform, result.platform)
        assertEquals(original.createdAt, result.createdAt)
        assertEquals(original.updatedAt, result.updatedAt)
    }

    @Test
    fun `should_preserveAllPlatforms_when_roundTrip`() {
        val userPublicId = UUID.randomUUID()
        val now = Instant.now()

        DevicePlatform.entries.forEach { platform ->
            val original =
                DeviceToken(
                    id = DeviceTokenId(1L),
                    userId = userPublicId,
                    token = "token-for-$platform",
                    platform = platform,
                    createdAt = now,
                    updatedAt = now,
                )

            val entity = with(mapper) { original.toJpaEntity(userInternalId = 1L) }
            val result = with(mapper) { entity.toDomain(userPublicId = userPublicId) }

            assertEquals(platform, result.platform, "DevicePlatform $platform 보존 실패")
        }
    }
}
