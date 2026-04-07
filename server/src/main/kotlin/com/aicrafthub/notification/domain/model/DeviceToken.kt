package com.aicrafthub.notification.domain.model

import com.aicrafthub.common.domain.model.BaseEntity
import java.time.Instant
import java.util.UUID

/**
 * 디바이스 토큰 도메인 엔티티.
 * 모바일 푸시 알림 전송을 위해 사용자의 디바이스 토큰을 관리한다.
 * userId는 UUID 타입으로 auth 모듈 의존을 방지한다.
 */
class DeviceToken(
    id: DeviceTokenId,
    val userId: UUID,
    val token: String,
    val platform: DevicePlatform,
    createdAt: Instant = Instant.now(),
    updatedAt: Instant = Instant.now(),
) : BaseEntity<DeviceTokenId>(id, createdAt, updatedAt) {
    companion object {
        /**
         * 새 디바이스 토큰을 생성한다.
         */
        fun create(
            userId: UUID,
            token: String,
            platform: DevicePlatform,
        ): DeviceToken =
            DeviceToken(
                id = DeviceTokenId.generate(),
                userId = userId,
                token = token,
                platform = platform,
            )
    }
}
