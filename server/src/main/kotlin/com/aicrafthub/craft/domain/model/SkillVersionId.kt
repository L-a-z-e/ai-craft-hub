package com.aicrafthub.craft.domain.model

import java.util.UUID

/**
 * 스킬 버전 식별자. UUID 기반.
 */
@JvmInline
value class SkillVersionId(
    val value: UUID,
) {
    companion object {
        fun generate(): SkillVersionId = SkillVersionId(UUID.randomUUID())

        fun from(value: String): SkillVersionId = SkillVersionId(UUID.fromString(value))
    }

    override fun toString(): String = value.toString()
}
