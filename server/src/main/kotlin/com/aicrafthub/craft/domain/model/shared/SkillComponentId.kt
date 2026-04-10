package com.aicrafthub.craft.domain.model.shared

import java.util.UUID

/**
 * 스킬 컴포넌트 식별자. UUID 기반으로 외부에 노출된다.
 */
@JvmInline
value class SkillComponentId(
    val value: UUID,
) {
    companion object {
        fun generate(): SkillComponentId = SkillComponentId(UUID.randomUUID())
    }

    override fun toString(): String = value.toString()
}
