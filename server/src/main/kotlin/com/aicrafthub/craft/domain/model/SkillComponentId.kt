package com.aicrafthub.craft.domain.model

import java.util.UUID

/**
 * 스킬 컴포넌트 식별자. UUID 기반.
 */
@JvmInline
value class SkillComponentId(
    val value: UUID,
) {
    companion object {
        fun generate(): SkillComponentId = SkillComponentId(UUID.randomUUID())

        fun from(value: String): SkillComponentId = SkillComponentId(UUID.fromString(value))
    }

    override fun toString(): String = value.toString()
}
