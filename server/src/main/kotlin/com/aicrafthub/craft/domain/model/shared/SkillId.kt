package com.aicrafthub.craft.domain.model.shared

import java.util.UUID

/**
 * 스킬 식별자. UUID 기반.
 */
@JvmInline
value class SkillId(
    val value: UUID,
) {
    companion object {
        fun generate(): SkillId = SkillId(UUID.randomUUID())

        fun from(value: String): SkillId = SkillId(UUID.fromString(value))
    }

    override fun toString(): String = value.toString()
}
