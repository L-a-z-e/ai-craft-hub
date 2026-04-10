package com.aicrafthub.craft.adapter.outbound.persistence.skill

import com.aicrafthub.craft.domain.model.shared.CategoryId
import com.aicrafthub.craft.domain.model.shared.QualityScore
import com.aicrafthub.craft.domain.model.shared.SemanticVersion
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillLicense
import com.aicrafthub.craft.domain.model.shared.SkillStatus
import com.aicrafthub.craft.domain.model.skill.Skill
import org.springframework.stereotype.Component
import java.util.UUID

/**
 * 스킬 JPA 엔티티 ↔ 도메인 모델 변환.
 */
@Component
class SkillMapper {
    /**
     * JPA 엔티티를 도메인 모델로 변환한다.
     * authorPublicId: users.id(Long) → users.public_id(UUID) 조회 결과 (Adapter에서 전달)
     * categoryPublicId: categories.id(Long) → categories.public_id(UUID) 조회 결과 (Adapter에서 전달)
     * tags는 별도 조인 테이블에서 로드하므로 파라미터로 받는다.
     * stats: skill_stats 테이블 조회 결과 (Adapter에서 전달). null이면 기본값 0.
     * qualityScore: skill_quality_scores 테이블 조회 결과 (Adapter에서 전달). null이면 없음.
     */
    fun SkillJpaEntity.toDomain(
        authorPublicId: UUID,
        categoryPublicId: UUID?,
        tags: List<String> = emptyList(),
        stats: SkillStatsJpaEntity? = null,
        qualityScore: QualityScore? = null,
    ): Skill =
        Skill(
            id = SkillId(publicId),
            internalId = id,
            authorId = authorPublicId,
            title = title,
            description = description,
            categoryId = categoryPublicId?.let { CategoryId(it) },
            tags = tags,
            version = SemanticVersion(version),
            status =
                runCatching {
                    SkillStatus.valueOf(status)
                }.getOrElse { throw IllegalStateException("잘못된 스킬 상태: $status") },
            license =
                runCatching {
                    SkillLicense.valueOf(license)
                }.getOrElse { throw IllegalStateException("잘못된 라이선스: $license") },
            skillMd = skillMd,
            qualityScore = qualityScore,
            avgRating = stats?.avgRating?.toDouble() ?: 0.0,
            reviewCount = stats?.reviewCount ?: 0,
            downloadCount = stats?.downloadCount ?: 0,
            price = price,
            previewContent = previewContent,
            thumbnailUrl = thumbnailUrl,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )

    /**
     * skill_quality_scores 엔티티를 도메인 QualityScore로 변환한다.
     * overall_score가 없으면 breakdown 평균으로 계산한다.
     */
    fun SkillQualityScoreJpaEntity.toQualityScore(): QualityScore? {
        val overallScore = overallScore?.toDouble() ?: return null
        val breakdown =
            buildMap {
                completeness?.let { put("completeness", it.toDouble()) }
                structure?.let { put("structure", it.toDouble()) }
                clarity?.let { put("clarity", it.toDouble()) }
                reusability?.let { put("reusability", it.toDouble()) }
                bestPractices?.let { put("best_practices", it.toDouble()) }
            }
        return runCatching {
            QualityScore(score = overallScore, breakdown = breakdown, reasoning = reasoning ?: "")
        }.getOrNull()
    }

    /**
     * 도메인 모델을 JPA 엔티티로 변환한다.
     * authorInternalId: users.public_id(UUID) → users.id(Long) 조회 결과 (Adapter에서 전달)
     * categoryInternalId: categories.public_id(UUID) → categories.id(Long) 조회 결과 (Adapter에서 전달)
     */
    fun Skill.toJpaEntity(
        authorInternalId: Long,
        categoryInternalId: Long?,
    ): SkillJpaEntity =
        SkillJpaEntity(
            id = internalId,
            publicId = id.value,
            authorId = authorInternalId,
            title = title,
            description = description,
            categoryId = categoryInternalId,
            version = version.value,
            status = status.name,
            license = license.name,
            skillMd = skillMd,
            price = price,
            previewContent = previewContent,
            thumbnailUrl = thumbnailUrl,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )
}
