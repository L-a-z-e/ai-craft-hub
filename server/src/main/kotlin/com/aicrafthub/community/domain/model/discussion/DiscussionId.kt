package com.aicrafthub.community.domain.model.discussion

import java.util.UUID

/** 디스커션 식별자 */
@JvmInline
value class DiscussionId(
    val value: UUID,
) {
    companion object {
        fun generate(): DiscussionId = DiscussionId(UUID.randomUUID())

        fun from(value: String): DiscussionId = DiscussionId(UUID.fromString(value))
    }

    override fun toString(): String = value.toString()
}
