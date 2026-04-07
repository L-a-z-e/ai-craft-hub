package com.aicrafthub.notification.adapter.outbound.persistence

import com.aicrafthub.notification.domain.model.DevicePlatform
import com.aicrafthub.notification.domain.model.DeviceToken
import com.aicrafthub.notification.domain.model.DeviceTokenId

/**
 * JPA 엔티티를 도메인 모델로 변환한다.
 */
fun DeviceTokenJpaEntity.toDomain(): DeviceToken =
    DeviceToken(
        id = DeviceTokenId(id),
        userId = userId,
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
 */
fun DeviceToken.toJpaEntity(): DeviceTokenJpaEntity =
    DeviceTokenJpaEntity(
        id = id.value,
        userId = userId,
        token = token,
        platform = platform.name,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
