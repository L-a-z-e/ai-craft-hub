package com.aicrafthub.craft.adapter.outbound.persistence.component

import com.aicrafthub.craft.domain.model.component.SkillComponent
import com.aicrafthub.craft.domain.model.shared.ComponentType
import com.aicrafthub.craft.domain.model.shared.SkillComponentId
import com.aicrafthub.craft.domain.model.shared.SkillId
import org.springframework.stereotype.Component

/**
 * 스킬 컴포넌트 JPA 엔티티 ↔ 도메인 모델 변환.
 */
@Component
class SkillComponentMapper {
    /**
     * JPA 엔티티를 도메인 모델로 변환한다.
     * skillPublicId: skills.id(Long) → skills.public_id(UUID) 조회 결과 (Adapter에서 전달)
     */
    fun SkillComponentJpaEntity.toDomain(skillPublicId: SkillId): SkillComponent =
        SkillComponent(
            id = SkillComponentId(publicId),
            skillId = skillPublicId,
            type =
                runCatching {
                    ComponentType.valueOf(type)
                }.getOrElse { throw IllegalStateException("잘못된 컴포넌트 타입: $type") },
            content = content,
            orderIndex = orderIndex,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )

    /**
     * 도메인 모델을 JPA 엔티티로 변환한다.
     * skillInternalId: skills.public_id(UUID) → skills.id(Long) 조회 결과 (Adapter에서 전달)
     * internalId: skill_components.id(Long). 0이면 신규 INSERT, 0이 아니면 UPDATE.
     */
    fun SkillComponent.toJpaEntity(
        skillInternalId: Long,
        internalId: Long = 0L,
    ): SkillComponentJpaEntity =
        SkillComponentJpaEntity(
            id = internalId,
            publicId = id.value,
            skillId = skillInternalId,
            type = type.name,
            content = content,
            orderIndex = orderIndex,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )
}
