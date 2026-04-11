package com.aicrafthub.community.domain.model.follow

import java.util.UUID

/** 팔로우 식별자 */
@JvmInline
value class FollowId(
    val value: UUID,
) {
    companion object {
        fun generate(): FollowId = FollowId(UUID.randomUUID())
    }

    override fun toString(): String = value.toString()
}
