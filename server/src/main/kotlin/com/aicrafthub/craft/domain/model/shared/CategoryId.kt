package com.aicrafthub.craft.domain.model.shared

import java.util.UUID

/**
 * 카테고리 식별자. UUID 기반.
 */
@JvmInline
value class CategoryId(
    val value: UUID,
) {
    companion object {
        fun generate(): CategoryId = CategoryId(UUID.randomUUID())

        fun from(value: String): CategoryId = CategoryId(UUID.fromString(value))
    }

    override fun toString(): String = value.toString()
}
