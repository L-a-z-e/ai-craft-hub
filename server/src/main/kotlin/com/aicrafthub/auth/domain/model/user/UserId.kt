package com.aicrafthub.auth.domain.model.user

import java.util.UUID

/**
 * 사용자 식별자. UUID 기반으로 외부 노출 시 추측 불가.
 */
@JvmInline
value class UserId(
    val value: UUID,
) {
    companion object {
        fun generate(): UserId = UserId(UUID.randomUUID())

        fun from(value: String): UserId = UserId(UUID.fromString(value))
    }

    override fun toString(): String = value.toString()
}
