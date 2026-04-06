package com.aicrafthub.craft.adapter.outbound.persistence

import com.aicrafthub.craft.domain.model.CategoryId
import com.aicrafthub.craft.domain.model.QualityScore
import com.aicrafthub.craft.domain.model.SemanticVersion
import com.aicrafthub.craft.domain.model.Skill
import com.aicrafthub.craft.domain.model.SkillId
import com.aicrafthub.craft.domain.model.SkillLicense
import com.aicrafthub.craft.domain.model.SkillStatus
import tools.jackson.databind.json.JsonMapper
import java.math.BigDecimal

private val jsonMapper: JsonMapper = JsonMapper.builder().build()

/**
 * JPA 엔티티를 도메인 모델로 변환한다.
 * tags는 별도 조인 테이블에서 로드하므로 파라미터로 받는다.
 */
fun SkillJpaEntity.toDomain(tags: List<String> = emptyList()): Skill =
    Skill(
        id = SkillId(id),
        authorId = authorId,
        title = title,
        description = description,
        categoryId = categoryId?.let { CategoryId(it) },
        tags = tags,
        version = SemanticVersion(version),
        status =
            runCatching {
                SkillStatus.valueOf(
                    status,
                )
            }.getOrElse { throw IllegalStateException("잘못된 스킬 상태: $status") },
        license =
            runCatching {
                SkillLicense.valueOf(
                    license,
                )
            }.getOrElse { throw IllegalStateException("잘못된 라이선스: $license") },
        skillMd = skillMd,
        qualityScore = qualityScore?.let { parseQualityScore(it) },
        avgRating = avgRating.toDouble(),
        reviewCount = reviewCount,
        downloadCount = downloadCount,
        price = price,
        previewContent = previewContent,
        thumbnailUrl = thumbnailUrl,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

/**
 * 도메인 모델을 JPA 엔티티로 변환한다.
 */
fun Skill.toJpaEntity(): SkillJpaEntity =
    SkillJpaEntity(
        id = id.value,
        authorId = authorId,
        title = title,
        description = description,
        categoryId = categoryId?.value,
        version = version.value,
        status = status.name,
        license = license.name,
        skillMd = skillMd,
        qualityScore = qualityScore?.let { serializeQualityScore(it) },
        avgRating = BigDecimal.valueOf(avgRating),
        reviewCount = reviewCount,
        downloadCount = downloadCount,
        price = price,
        previewContent = previewContent,
        thumbnailUrl = thumbnailUrl,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

private fun parseQualityScore(json: String): QualityScore {
    val typeRef = object : tools.jackson.core.type.TypeReference<Map<String, Any>>() {}
    val map: Map<String, Any> = jsonMapper.readValue(json, typeRef)
    val score = (map["score"] as? Number)?.toDouble() ?: 0.0
    val breakdownRaw = (map["breakdown"] as? Map<*, *>) ?: emptyMap<String, Any>()
    val breakdown =
        breakdownRaw.entries.associate { (k, v) ->
            k.toString() to ((v as? Number)?.toDouble() ?: 0.0)
        }
    return QualityScore(score = score, breakdown = breakdown)
}

private fun serializeQualityScore(qualityScore: QualityScore): String =
    jsonMapper.writeValueAsString(
        mapOf(
            "score" to qualityScore.score,
            "breakdown" to qualityScore.breakdown,
        ),
    )
