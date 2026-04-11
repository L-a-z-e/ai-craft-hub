package com.aicrafthub.craft.adapter.outbound.persistence.version

import com.aicrafthub.craft.domain.model.shared.SemanticVersion
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillVersionId
import com.aicrafthub.craft.domain.model.version.SkillVersion
import org.springframework.stereotype.Component

/**
 * 스킬 버전 JPA 엔티티 ↔ 도메인 모델 변환.
 */
@Component
class SkillVersionMapper {
    /**
     * JPA 엔티티를 도메인 모델로 변환한다.
     * skillPublicId: skills.id(Long) → skills.public_id(UUID) 조회 결과 (Adapter에서 전달)
     */
    fun SkillVersionJpaEntity.toDomain(skillPublicId: SkillId): SkillVersion =
        SkillVersion(
            id = SkillVersionId(id),
            skillId = skillPublicId,
            version = SemanticVersion(version),
            content = content,
            changelog = changelog,
            createdAt = createdAt,
        )

    /**
     * 도메인 모델을 JPA 엔티티로 변환한다.
     * skillInternalId: skills.public_id(UUID) → skills.id(Long) 조회 결과 (Adapter에서 전달)
     */
    fun SkillVersion.toJpaEntity(skillInternalId: Long): SkillVersionJpaEntity =
        SkillVersionJpaEntity(
            id = id.value,
            skillId = skillInternalId,
            version = version.value,
            content = content,
            changelog = changelog,
            createdAt = createdAt,
        )
}
