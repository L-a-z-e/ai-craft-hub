package com.aicrafthub.notification.application.service

import com.aicrafthub.notification.application.port.outbound.devicetoken.DeviceTokenRepository
import com.aicrafthub.notification.application.service.devicetoken.DeviceTokenService
import com.aicrafthub.notification.domain.model.devicetoken.DevicePlatform
import com.aicrafthub.notification.domain.model.devicetoken.DeviceToken
import com.aicrafthub.notification.domain.model.devicetoken.DeviceTokenId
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
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("DeviceTokenService")
class DeviceTokenServiceTest {
    private val deviceTokenRepository = mockk<DeviceTokenRepository>()
    private lateinit var service: DeviceTokenService

    @BeforeEach
    fun setUp() {
        service = DeviceTokenService(deviceTokenRepository)
    }

    // --- 헬퍼 ---

    private fun makeToken(
        userId: UUID,
        token: String = "ExponentPushToken[test_${System.nanoTime()}]",
        platform: DevicePlatform = DevicePlatform.IOS,
    ): DeviceToken {
        val now = Instant.now()
        return DeviceToken(
            id = DeviceTokenId(1L),
            userId = userId,
            token = token,
            platform = platform,
            createdAt = now,
            updatedAt = now,
        )
    }

    @Nested
    @DisplayName("디바이스 토큰 등록")
    inner class Register {
        @Test
        fun `should_registerNewToken_when_tokenNotExists`() {
            val userId = UUID.randomUUID()
            val token = "ExponentPushToken[new_device]"
            val platform = DevicePlatform.ANDROID
            val savedToken = makeToken(userId, token, platform)
            val capturedSlot = slot<DeviceToken>()

            every { deviceTokenRepository.findByToken(token) } returns null
            every { deviceTokenRepository.save(capture(capturedSlot)) } returns savedToken

            val result = service.register(userId, token, platform)

            assertNotNull(result)
            assertEquals(userId, result.userId)
            assertEquals(token, result.token)
            assertEquals(platform, result.platform)
            verify { deviceTokenRepository.save(any()) }
        }

        @Test
        fun `should_returnExisting_when_sameUserSameToken`() {
            val userId = UUID.randomUUID()
            val token = "ExponentPushToken[existing]"
            val existingToken = makeToken(userId, token)

            every { deviceTokenRepository.findByToken(token) } returns existingToken

            val result = service.register(userId, token, DevicePlatform.IOS)

            // 이미 등록된 경우 저장 없이 그대로 반환
            assertEquals(existingToken, result)
            verify(exactly = 0) { deviceTokenRepository.save(any()) }
            verify(exactly = 0) { deviceTokenRepository.deleteByToken(any()) }
        }

        @Test
        fun `should_reassignToken_when_differentUserHasSameToken`() {
            val oldUserId = UUID.randomUUID()
            val newUserId = UUID.randomUUID()
            val token = "ExponentPushToken[transferred]"
            val oldToken = makeToken(oldUserId, token)
            val newSavedToken = makeToken(newUserId, token)

            every { deviceTokenRepository.findByToken(token) } returns oldToken
            every { deviceTokenRepository.deleteByToken(token) } just runs
            every { deviceTokenRepository.save(any()) } returns newSavedToken

            val result = service.register(newUserId, token, DevicePlatform.IOS)

            // 기기 양도: 기존 토큰 삭제 후 새 토큰 저장
            assertEquals(newUserId, result.userId)
            verify { deviceTokenRepository.deleteByToken(token) }
            verify { deviceTokenRepository.save(any()) }
        }

        @Test
        fun `should_unregisterToken_when_called`() {
            val userId = UUID.randomUUID()
            val token = "ExponentPushToken[to_remove]"

            every { deviceTokenRepository.deleteByUserIdAndToken(userId, token) } just runs

            service.unregister(userId, token)

            verify { deviceTokenRepository.deleteByUserIdAndToken(userId, token) }
        }
    }
}
