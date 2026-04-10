package com.aicrafthub.review.domain.model.review

import java.util.UUID

@JvmInline
value class ReviewId(
    val value: UUID,
) {
    companion object {
        fun generate(): ReviewId = ReviewId(UUID.randomUUID())

        fun from(value: String): ReviewId = ReviewId(UUID.fromString(value))
    }

    override fun toString(): String = value.toString()
}
