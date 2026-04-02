package com.aicrafthub.market.application.dto

import com.aicrafthub.market.application.port.outbound.MarketSkillDetail
import com.aicrafthub.market.domain.model.MarketSkillSummary
import java.time.Instant
import java.util.UUID

/** 검색 결과 (페이지네이션 포함) */
data class SearchSkillResult(
    val items: List<SearchSkillItemResult>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int,
)

/** 검색 결과 항목 */
data class SearchSkillItemResult(
    val id: UUID,
    val title: String,
    val description: String,
    val authorNickname: String?,
    val categoryName: String?,
    val tags: List<String>,
    val version: String,
    val license: String,
    val avgRating: Double,
    val reviewCount: Int,
    val downloadCount: Int,
    val thumbnailUrl: String?,
    val createdAt: Instant,
) {
    companion object {
        fun from(summary: MarketSkillSummary): SearchSkillItemResult =
            SearchSkillItemResult(
                id = summary.id,
                title = summary.title,
                description = summary.description,
                authorNickname = summary.authorNickname,
                categoryName = summary.categoryName,
                tags = summary.tags,
                version = summary.version,
                license = summary.license,
                avgRating = summary.avgRating,
                reviewCount = summary.reviewCount,
                downloadCount = summary.downloadCount,
                thumbnailUrl = summary.thumbnailUrl,
                createdAt = summary.createdAt,
            )
    }
}

/** 품질 점수 결과 */
data class QualityScoreResult(
    val score: Double,
    val breakdown: Map<String, Double>,
)

/** 마켓 스킬 상세 결과 */
data class MarketSkillDetailResult(
    val id: UUID,
    val title: String,
    val description: String,
    val authorId: UUID,
    val authorNickname: String?,
    val categoryName: String?,
    val tags: List<String>,
    val version: String,
    val license: String,
    val skillMd: String?,
    val qualityScore: QualityScoreResult?,
    val avgRating: Double,
    val reviewCount: Int,
    val downloadCount: Int,
    val thumbnailUrl: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        fun from(detail: MarketSkillDetail): MarketSkillDetailResult =
            MarketSkillDetailResult(
                id = detail.id,
                title = detail.title,
                description = detail.description,
                authorId = detail.authorId,
                authorNickname = detail.authorNickname,
                categoryName = detail.categoryName,
                tags = detail.tags,
                version = detail.version,
                license = detail.license,
                skillMd = detail.skillMd,
                qualityScore =
                    detail.qualityScore?.let {
                        QualityScoreResult(score = it.score, breakdown = it.breakdown)
                    },
                avgRating = detail.avgRating,
                reviewCount = detail.reviewCount,
                downloadCount = detail.downloadCount,
                thumbnailUrl = detail.thumbnailUrl,
                createdAt = detail.createdAt,
                updatedAt = detail.updatedAt,
            )
    }
}
