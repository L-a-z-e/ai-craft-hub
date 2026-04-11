package com.aicrafthub.craft.adapter.outbound.persistence

import com.aicrafthub.craft.adapter.outbound.persistence.component.SkillComponentMapper
import com.aicrafthub.craft.domain.model.component.SkillComponent
import com.aicrafthub.craft.domain.model.shared.ComponentType
import com.aicrafthub.craft.domain.model.shared.SkillComponentId
import com.aicrafthub.craft.domain.model.shared.SkillId
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("SkillComponentMapper Round-trip")
class SkillComponentMapperTest {
    private val mapper = SkillComponentMapper()

    @Test
    fun `should_preserveAllFields_when_roundTrip`() {
        val publicId = UUID.randomUUID()
        val skillPublicId = SkillId(UUID.randomUUID())
        val skillInternalId = 7L
        val now = Instant.now()

        val original =
            SkillComponent(
                id = SkillComponentId(publicId),
                skillId = skillPublicId,
                type = ComponentType.PROMPT,
                content = "당신은 친절한 AI 어시스턴트입니다.",
                orderIndex = 1,
                createdAt = now,
                updatedAt = now,
            )

        // domain → entity (skillInternalId 주입)
        val entity = with(mapper) { original.toJpaEntity(skillInternalId = skillInternalId) }

        // entity → domain (skillPublicId 주입)
        val result = with(mapper) { entity.toDomain(skillPublicId = skillPublicId) }

        assertEquals(original.id, result.id)
        assertEquals(original.skillId, result.skillId)
        assertEquals(original.type, result.type)
        assertEquals(original.content, result.content)
        assertEquals(original.orderIndex, result.orderIndex)
        assertEquals(original.createdAt, result.createdAt)
        assertEquals(original.updatedAt, result.updatedAt)
    }

    @Test
    fun `should_preserveAllComponentTypes_when_roundTrip`() {
        val skillPublicId = SkillId(UUID.randomUUID())
        val now = Instant.now()

        ComponentType.entries.forEach { componentType ->
            val original =
                SkillComponent(
                    id = SkillComponentId(UUID.randomUUID()),
                    skillId = skillPublicId,
                    type = componentType,
                    content = "테스트 내용 ($componentType)",
                    orderIndex = 0,
                    createdAt = now,
                    updatedAt = now,
                )

            val entity = with(mapper) { original.toJpaEntity(skillInternalId = 1L) }
            val result = with(mapper) { entity.toDomain(skillPublicId = skillPublicId) }

            assertEquals(componentType, result.type, "ComponentType $componentType 보존 실패")
        }
    }
}
