package com.aicrafthub.craft.domain.model.version

import com.aicrafthub.common.domain.model.BaseEntity
import com.aicrafthub.craft.domain.model.shared.SemanticVersion
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillVersionId
import java.time.Instant

/**
 * 스킬 버전 스냅샷. 게시 시점의 스킬 내용을 보존한다.
 * content는 게시 시점의 SKILL.md 전문이다.
 */
class SkillVersion(
    id: SkillVersionId,
    val skillId: SkillId,
    val version: SemanticVersion,
    val content: String,
    val changelog: String? = null,
    createdAt: Instant = Instant.now(),
) : BaseEntity<SkillVersionId>(id, createdAt, createdAt) {
    companion object {
        fun create(
            skillId: SkillId,
            version: SemanticVersion,
            content: String,
            changelog: String? = null,
        ): SkillVersion =
            SkillVersion(
                id = SkillVersionId.generate(),
                skillId = skillId,
                version = version,
                content = content,
                changelog = changelog,
            )
    }
}
