package com.aicrafthub.notification.adapter.outbound.persistence.devicetoken

import com.aicrafthub.notification.domain.model.devicetoken.DevicePlatform
import com.aicrafthub.notification.domain.model.devicetoken.DeviceToken
import com.aicrafthub.notification.domain.model.devicetoken.DeviceTokenId
import org.springframework.stereotype.Component
import java.util.UUID

/**
 * 디바이스 토큰 JPA 엔티티 ↔ 도메인 모델 변환.
 */
@Component
class DeviceTokenMapper {
    /**
     * JPA 엔티티를 도메인 모델로 변환한다.
     * userPublicId는 Adapter에서 users.id(Long) → users.public_id(UUID) 조회 후 전달한다.
     */
    fun DeviceTokenJpaEntity.toDomain(userPublicId: UUID): DeviceToken =
        DeviceToken(
            id = DeviceTokenId(id),
            userId = userPublicId,
            token = token,
            platform =
                runCatching {
                    DevicePlatform.valueOf(platform)
                }.getOrElse { throw IllegalStateException("잘못된 디바이스 플랫폼: $platform") },
            createdAt = createdAt,
            updatedAt = updatedAt,
        )

    /**
     * 도메인 모델을 JPA 엔티티로 변환한다.
     * userInternalId는 Adapter에서 users.public_id(UUID) → users.id(Long) 조회 후 전달한다.
     */
    fun DeviceToken.toJpaEntity(userInternalId: Long): DeviceTokenJpaEntity =
        DeviceTokenJpaEntity(
            id = id.value,
            userId = userInternalId,
            token = token,
            platform = platform.name,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )
}
