package com.aicrafthub.craft.adapter.outbound.persistence

import com.aicrafthub.craft.adapter.outbound.persistence.skill.SkillMapper
import com.aicrafthub.craft.adapter.outbound.persistence.skill.SkillStatsJpaEntity
import com.aicrafthub.craft.domain.model.shared.CategoryId
import com.aicrafthub.craft.domain.model.shared.QualityScore
import com.aicrafthub.craft.domain.model.shared.SemanticVersion
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillLicense
import com.aicrafthub.craft.domain.model.shared.SkillStatus
import com.aicrafthub.craft.domain.model.skill.Skill
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Test
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Suppress("NonAsciiCharacters")
@DisplayName("SkillMapper Round-trip")
class SkillMapperTest {
    private val mapper = SkillMapper()

    @Test
    fun `should_preserveAllFields_when_roundTrip`() {
        val publicId = UUID.randomUUID()
        val authorPublicId = UUID.randomUUID()
        val authorInternalId = 5L
        val categoryPublicId = UUID.randomUUID()
        val categoryInternalId = 3L
        val now = Instant.now()

        val qualityScore =
            QualityScore(
                score = 0.85,
                breakdown =
                    mapOf(
                        "completeness" to 0.90,
                        "structure" to 0.80,
                        "clarity" to 0.85,
                        "reusability" to 0.80,
                        "best_practices" to 0.90,
                    ),
                reasoning = "AI 분석 근거 테스트",
            )

        val original =
            Skill(
                id = SkillId(publicId),
                internalId = 10L,
                authorId = authorPublicId,
                title = "GPT 프롬프트 최적화",
                description = "효과적인 프롬프트 작성 기법",
                categoryId = CategoryId(categoryPublicId),
                tags = listOf("AI", "GPT", "prompt"),
                version = SemanticVersion("1.2.0"),
                status = SkillStatus.PUBLISHED,
                license = SkillLicense.PAID_COMMERCIAL,
                skillMd = "# 스킬 내용\n프롬프트 최적화 방법",
                qualityScore = qualityScore,
                avgRating = 4.5,
                reviewCount = 20,
                downloadCount = 150,
                price = BigDecimal("9900"),
                previewContent = "미리보기 내용",
                thumbnailUrl = "https://cdn.example.com/thumb.jpg",
                createdAt = now,
                updatedAt = now,
            )

        val stats =
            SkillStatsJpaEntity(
                skillId = 10L,
                avgRating = original.avgRating.toBigDecimal(),
                reviewCount = original.reviewCount,
                downloadCount = original.downloadCount,
                viewCount = 0,
                updatedAt = now,
            )

        // domain → entity
        val entity =
            with(mapper) {
                original.toJpaEntity(
                    authorInternalId = authorInternalId,
                    categoryInternalId = categoryInternalId,
                )
            }

        // entity → domain (외부 참조 파라미터 동일값 주입)
        val result =
            with(mapper) {
                entity.toDomain(
                    authorPublicId = authorPublicId,
                    categoryPublicId = categoryPublicId,
                    tags = original.tags,
                    stats = stats,
                    qualityScore = qualityScore,
                )
            }

        assertEquals(original.id, result.id)
        assertEquals(original.internalId, result.internalId)
        assertEquals(original.authorId, result.authorId)
        assertEquals(original.title, result.title)
        assertEquals(original.description, result.description)
        assertEquals(original.categoryId, result.categoryId)
        assertEquals(original.tags, result.tags)
        assertEquals(original.version, result.version)
        assertEquals(original.status, result.status)
        assertEquals(original.license, result.license)
        assertEquals(original.skillMd, result.skillMd)
        assertEquals(original.avgRating, result.avgRating)
        assertEquals(original.reviewCount, result.reviewCount)
        assertEquals(original.downloadCount, result.downloadCount)
        assertEquals(original.price, result.price)
        assertEquals(original.previewContent, result.previewContent)
        assertEquals(original.thumbnailUrl, result.thumbnailUrl)
        assertEquals(original.createdAt, result.createdAt)
        assertEquals(original.updatedAt, result.updatedAt)
        // qualityScore는 파라미터로 동일하게 전달되므로 일치
        assertEquals(original.qualityScore, result.qualityScore)
    }

    @Test
    fun `should_preserveFields_when_roundTripWithNullOptionals`() {
        val publicId = UUID.randomUUID()
        val authorPublicId = UUID.randomUUID()
        val now = Instant.now()

        val original =
            Skill(
                id = SkillId(publicId),
                internalId = 1L,
                authorId = authorPublicId,
                title = "기본 스킬",
                description = "기본 설명",
                categoryId = null,
                tags = emptyList(),
                version = SemanticVersion("0.1.0"),
                status = SkillStatus.DRAFT,
                license = SkillLicense.FREE_OPEN,
                skillMd = null,
                qualityScore = null,
                avgRating = 0.0,
                reviewCount = 0,
                downloadCount = 0,
                price = null,
                previewContent = null,
                thumbnailUrl = null,
                createdAt = now,
                updatedAt = now,
            )

        val entity =
            with(mapper) {
                original.toJpaEntity(
                    authorInternalId = 1L,
                    categoryInternalId = null,
                )
            }

        val result =
            with(mapper) {
                entity.toDomain(
                    authorPublicId = authorPublicId,
                    categoryPublicId = null,
                    tags = emptyList(),
                    stats = null,
                    qualityScore = null,
                )
            }

        assertEquals(original.id, result.id)
        assertEquals(original.categoryId, result.categoryId)
        assertEquals(original.tags, result.tags)
        assertEquals(original.skillMd, result.skillMd)
        assertEquals(original.qualityScore, result.qualityScore)
        assertEquals(original.price, result.price)
        assertEquals(original.thumbnailUrl, result.thumbnailUrl)
    }
}
