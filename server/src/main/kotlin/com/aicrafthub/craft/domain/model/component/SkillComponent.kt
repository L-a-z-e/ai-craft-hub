package com.aicrafthub.craft.domain.model.component

import com.aicrafthub.common.domain.model.BaseEntity
import com.aicrafthub.craft.domain.model.shared.ComponentType
import com.aicrafthub.craft.domain.model.shared.SkillComponentId
import com.aicrafthub.craft.domain.model.shared.SkillId
import java.time.Instant

/**
 * 스킬 컴포넌트. Prompt, Context, Tool, Output 중 하나.
 */
class SkillComponent(
    id: SkillComponentId,
    val skillId: SkillId,
    val type: ComponentType,
    val content: String,
    val orderIndex: Int = 0,
    createdAt: Instant = Instant.now(),
    updatedAt: Instant = Instant.now(),
) : BaseEntity<SkillComponentId>(id, createdAt, updatedAt) {
    fun updateContent(content: String): SkillComponent =
        SkillComponent(
            id = id,
            skillId = skillId,
            type = type,
            content = content,
            orderIndex = orderIndex,
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )

    fun reorder(orderIndex: Int): SkillComponent =
        SkillComponent(
            id = id,
            skillId = skillId,
            type = type,
            content = content,
            orderIndex = orderIndex,
            createdAt = createdAt,
            updatedAt = Instant.now(),
        )

    companion object {
        fun create(
            skillId: SkillId,
            type: ComponentType,
            content: String,
            orderIndex: Int = 0,
        ): SkillComponent =
            SkillComponent(
                id = SkillComponentId.generate(),
                skillId = skillId,
                type = type,
                content = content,
                orderIndex = orderIndex,
            )
    }
}
