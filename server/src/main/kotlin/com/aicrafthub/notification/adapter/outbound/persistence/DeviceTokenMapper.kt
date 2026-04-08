package com.aicrafthub.notification.adapter.outbound.persistence

import com.aicrafthub.notification.domain.model.DevicePlatform
import com.aicrafthub.notification.domain.model.DeviceToken
import com.aicrafthub.notification.domain.model.DeviceTokenId
import java.util.UUID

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
