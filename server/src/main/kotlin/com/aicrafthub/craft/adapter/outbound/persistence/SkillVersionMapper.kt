package com.aicrafthub.craft.adapter.outbound.persistence

import com.aicrafthub.craft.domain.model.SemanticVersion
import com.aicrafthub.craft.domain.model.SkillId
import com.aicrafthub.craft.domain.model.SkillVersion
import com.aicrafthub.craft.domain.model.SkillVersionId

/**
 * 스킬 버전 JPA 엔티티를 도메인 모델로 변환한다.
 */
fun SkillVersionJpaEntity.toDomain(): SkillVersion =
    SkillVersion(
        id = SkillVersionId(id),
        skillId = SkillId(skillId),
        version = SemanticVersion(version),
        content = content,
        changelog = changelog,
        createdAt = createdAt,
    )

/**
 * 스킬 버전 도메인 모델을 JPA 엔티티로 변환한다.
 */
fun SkillVersion.toJpaEntity(): SkillVersionJpaEntity =
    SkillVersionJpaEntity(
        id = id.value,
        skillId = skillId.value,
        version = version.value,
        content = content,
        changelog = changelog,
        createdAt = createdAt,
    )
