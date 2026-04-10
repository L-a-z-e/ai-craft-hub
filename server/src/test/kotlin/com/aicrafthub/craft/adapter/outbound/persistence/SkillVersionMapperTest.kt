package com.aicrafthub.craft.adapter.outbound.persistence

import com.aicrafthub.craft.adapter.outbound.persistence.version.SkillVersionMapper
import com.aicrafthub.craft.domain.model.shared.SemanticVersion
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillVersionId
import com.aicrafthub.craft.domain.model.version.SkillVersion
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("SkillVersionMapper Round-trip")
class SkillVersionMapperTest {
    private val mapper = SkillVersionMapper()

    @Test
    fun `should_preserveAllFields_when_roundTrip`() {
        val versionId = 55L
        val skillPublicId = SkillId(UUID.randomUUID())
        val skillInternalId = 12L
        val now = Instant.now()

        // SkillVersion은 createdAt만 있으며 updatedAt = createdAt으로 초기화
        val original =
            SkillVersion(
                id = SkillVersionId(versionId),
                skillId = skillPublicId,
                version = SemanticVersion("1.0.0"),
                content = "# 스킬 내용\n버전 1.0.0 릴리즈 내용",
                changelog = "초기 릴리즈",
                createdAt = now,
            )

        // domain → entity (skillInternalId 주입)
        val entity = with(mapper) { original.toJpaEntity(skillInternalId = skillInternalId) }

        // entity → domain (skillPublicId 주입)
        val result = with(mapper) { entity.toDomain(skillPublicId = skillPublicId) }

        assertEquals(original.id, result.id)
        assertEquals(original.skillId, result.skillId)
        assertEquals(original.version, result.version)
        assertEquals(original.content, result.content)
        assertEquals(original.changelog, result.changelog)
        assertEquals(original.createdAt, result.createdAt)
    }

    @Test
    fun `should_preserveFields_when_nullChangelog`() {
        val skillPublicId = SkillId(UUID.randomUUID())
        val now = Instant.now()

        val original =
            SkillVersion(
                id = SkillVersionId(1L),
                skillId = skillPublicId,
                version = SemanticVersion("0.1.0"),
                content = "초기 콘텐츠",
                changelog = null,
                createdAt = now,
            )

        val entity = with(mapper) { original.toJpaEntity(skillInternalId = 1L) }
        val result = with(mapper) { entity.toDomain(skillPublicId = skillPublicId) }

        assertEquals(original.id, result.id)
        assertEquals(original.changelog, result.changelog)
    }
}
