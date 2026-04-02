package com.aicrafthub.craft.adapter.outbound.persistence

import com.aicrafthub.craft.domain.model.ComponentType
import com.aicrafthub.craft.domain.model.SkillComponent
import com.aicrafthub.craft.domain.model.SkillComponentId
import com.aicrafthub.craft.domain.model.SkillId

/**
 * 스킬 컴포넌트 JPA 엔티티를 도메인 모델로 변환한다.
 */
fun SkillComponentJpaEntity.toDomain(): SkillComponent =
    SkillComponent(
        id = SkillComponentId(id),
        skillId = SkillId(skillId),
        type =
            runCatching {
                ComponentType.valueOf(
                    type,
                )
            }.getOrElse { throw IllegalStateException("잘못된 컴포넌트 타입: $type") },
        content = content,
        orderIndex = orderIndex,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

/**
 * 스킬 컴포넌트 도메인 모델을 JPA 엔티티로 변환한다.
 */
fun SkillComponent.toJpaEntity(): SkillComponentJpaEntity =
    SkillComponentJpaEntity(
        id = id.value,
        skillId = skillId.value,
        type = type.name,
        content = content,
        orderIndex = orderIndex,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
