package com.aicrafthub.common.domain.model

import java.time.Instant

/**
 * 감사(audit) 필드를 포함하는 도메인 엔티티 기본 클래스.
 * ID 타입을 제네릭으로 받아 UUID, Long 등 다양한 식별자를 지원한다.
 */
abstract class BaseEntity<ID>(
    val id: ID,
    val createdAt: Instant = Instant.now(),
    val updatedAt: Instant = Instant.now(),
)
