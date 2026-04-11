package com.aicrafthub.craft.application.dto.skill

import com.aicrafthub.craft.domain.model.component.SkillComponent
import com.aicrafthub.craft.domain.model.shared.QualityScore
import com.aicrafthub.craft.domain.model.skill.Skill
import com.aicrafthub.craft.domain.model.version.SkillVersion
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/**
 * 스킬 상세 결과.
 */
data class SkillResult(
    val id: UUID,
    val authorId: UUID,
    val title: String,
    val description: String,
    val categoryId: UUID?,
    val tags: List<String>,
    val version: String,
    val status: String,
    val license: String,
    val skillMd: String?,
    val qualityScore: QualityScoreResult?,
    val avgRating: Double,
    val reviewCount: Int,
    val downloadCount: Int,
    val price: BigDecimal?,
    val previewContent: String?,
    val thumbnailUrl: String?,
    val components: List<SkillComponentResult> = emptyList(),
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        /**
         * 도메인 모델에서 결과 DTO를 생성한다.
         */
        fun from(
            skill: Skill,
            components: List<SkillComponent> = emptyList(),
        ): SkillResult =
            SkillResult(
                id = skill.id.value,
                authorId = skill.authorId,
                title = skill.title,
                description = skill.description,
                categoryId = skill.categoryId?.value,
                tags = skill.tags,
                version = skill.version.value,
                status = skill.status.name,
                license = skill.license.name,
                skillMd = skill.skillMd,
                qualityScore = skill.qualityScore?.let { QualityScoreResult.from(it) },
                avgRating = skill.avgRating,
                reviewCount = skill.reviewCount,
                downloadCount = skill.downloadCount,
                price = skill.price,
                previewContent = skill.previewContent,
                thumbnailUrl = skill.thumbnailUrl,
                components = components.map { SkillComponentResult.from(it) },
                createdAt = skill.createdAt,
                updatedAt = skill.updatedAt,
            )
    }
}

/**
 * 스킬 목록 요약 결과.
 */
data class SkillSummaryResult(
    val id: UUID,
    val title: String,
    val description: String,
    val status: String,
    val version: String,
    val categoryName: String?,
    val avgRating: Double,
    val thumbnailUrl: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
)

/**
 * 스킬 버전 결과.
 */
data class SkillVersionResult(
    val id: Long,
    val version: String,
    val changelog: String?,
    val createdAt: Instant,
) {
    companion object {
        /**
         * 도메인 모델에서 버전 결과 DTO를 생성한다.
         */
        fun from(skillVersion: SkillVersion): SkillVersionResult =
            SkillVersionResult(
                id = skillVersion.id.value,
                version = skillVersion.version.value,
                changelog = skillVersion.changelog,
                createdAt = skillVersion.createdAt,
            )
    }
}

/**
 * 스킬 컴포넌트 결과.
 */
data class SkillComponentResult(
    val id: UUID,
    val type: String,
    val content: String,
    val orderIndex: Int,
) {
    companion object {
        /**
         * 도메인 모델에서 컴포넌트 결과 DTO를 생성한다.
         */
        fun from(component: SkillComponent): SkillComponentResult =
            SkillComponentResult(
                id = component.id.value,
                type = component.type.name,
                content = component.content,
                orderIndex = component.orderIndex,
            )
    }
}

/**
 * 품질 점수 결과.
 */
data class QualityScoreResult(
    val score: Double,
    val breakdown: Map<String, Double>,
) {
    companion object {
        /**
         * 도메인 모델에서 품질 점수 결과 DTO를 생성한다.
         */
        fun from(qualityScore: QualityScore): QualityScoreResult =
            QualityScoreResult(
                score = qualityScore.score,
                breakdown = qualityScore.breakdown,
            )
    }
}

/**
 * 파일 업로드 URL 결과.
 */
data class UploadUrlResult(
    val uploadUrl: String,
    val fileUrl: String,
    val expiresInSeconds: Long,
)

/**
 * 스킬 익스포트 결과.
 */
data class ExportResult(
    val content: String,
    val fileName: String,
)
