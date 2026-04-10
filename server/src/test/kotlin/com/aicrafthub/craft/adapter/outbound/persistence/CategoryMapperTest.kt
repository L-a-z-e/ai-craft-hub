package com.aicrafthub.craft.adapter.outbound.persistence

import com.aicrafthub.craft.adapter.outbound.persistence.category.CategoryMapper
import com.aicrafthub.craft.domain.model.category.Category
import com.aicrafthub.craft.domain.model.shared.CategoryId
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("CategoryMapper Round-trip")
class CategoryMapperTest {
    private val mapper = CategoryMapper()

    @Test
    fun `should_preserveAllFields_when_roundTrip`() {
        val publicId = UUID.randomUUID()
        val parentPublicId = CategoryId(UUID.randomUUID())
        val parentInternalId = 7L
        val now = Instant.now()

        val original =
            Category(
                id = CategoryId(publicId),
                internalId = 3L,
                name = "AI 개발",
                slug = "ai-dev",
                description = "AI 개발 관련 카테고리",
                parentId = parentPublicId,
                orderIndex = 2,
                createdAt = now,
                updatedAt = now,
            )

        // domain → entity (parentInternalId 주입)
        val entity = with(mapper) { original.toJpaEntity(parentInternalId = parentInternalId) }

        // entity → domain (parentPublicId 주입)
        val result = with(mapper) { entity.toDomain(parentPublicId = parentPublicId) }

        assertEquals(original.id, result.id)
        assertEquals(original.internalId, result.internalId)
        assertEquals(original.name, result.name)
        assertEquals(original.slug, result.slug)
        assertEquals(original.description, result.description)
        assertEquals(original.parentId, result.parentId)
        assertEquals(original.orderIndex, result.orderIndex)
        assertEquals(original.createdAt, result.createdAt)
        assertEquals(original.updatedAt, result.updatedAt)
    }

    @Test
    fun `should_preserveAllFields_when_roundTripWithoutParent`() {
        val publicId = UUID.randomUUID()
        val now = Instant.now()

        val original =
            Category(
                id = CategoryId(publicId),
                internalId = 1L,
                name = "루트 카테고리",
                slug = "root",
                description = null,
                parentId = null,
                orderIndex = 0,
                createdAt = now,
                updatedAt = now,
            )

        val entity = with(mapper) { original.toJpaEntity(parentInternalId = null) }
        val result = with(mapper) { entity.toDomain(parentPublicId = null) }

        assertEquals(original.id, result.id)
        assertEquals(original.internalId, result.internalId)
        assertEquals(original.name, result.name)
        assertEquals(original.slug, result.slug)
        assertEquals(original.description, result.description)
        assertEquals(original.parentId, result.parentId)
        assertEquals(original.orderIndex, result.orderIndex)
        assertEquals(original.createdAt, result.createdAt)
        assertEquals(original.updatedAt, result.updatedAt)
    }
}
