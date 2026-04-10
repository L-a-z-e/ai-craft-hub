package com.aicrafthub.market.application.dto.search

import com.aicrafthub.market.application.port.outbound.search.MarketSkillDetail
import com.aicrafthub.market.domain.model.search.MarketSkillSummary
import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant
import java.util.UUID

/** 검색 결과 (페이지네이션 포함) */
@Schema(description = "마켓 스킬 검색 결과")
data class SearchSkillResult(
    @Schema(description = "검색 결과 항목 목록")
    val items: List<SearchSkillItemResult>,
    @Schema(description = "현재 페이지 번호", example = "0")
    val page: Int,
    @Schema(description = "페이지 크기", example = "20")
    val size: Int,
    @Schema(description = "전체 항목 수", example = "125")
    val totalElements: Long,
    @Schema(description = "전체 페이지 수", example = "7")
    val totalPages: Int,
)

/** 검색 결과 항목 */
@Schema(description = "마켓 스킬 요약 정보")
data class SearchSkillItemResult(
    @Schema(description = "스킬 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    val id: UUID,
    @Schema(description = "스킬 제목", example = "Code Review Assistant")
    val title: String,
    @Schema(description = "스킬 설명", example = "AI 기반 코드 리뷰 어시스턴트")
    val description: String,
    @Schema(description = "작성자 닉네임", example = "CraftMaster")
    val authorNickname: String?,
    @Schema(description = "카테고리명", example = "Prompt Engineering")
    val categoryName: String?,
    @Schema(description = "태그 목록", example = "[\"code-review\", \"quality\"]")
    val tags: List<String>,
    @Schema(description = "버전", example = "1.2.0")
    val version: String,
    @Schema(description = "라이선스", example = "FREE_OPEN")
    val license: String,
    @Schema(description = "평균 평점", example = "4.5")
    val avgRating: Double,
    @Schema(description = "리뷰 수", example = "12")
    val reviewCount: Int,
    @Schema(description = "다운로드 수", example = "156")
    val downloadCount: Int,
    @Schema(description = "썸네일 URL", example = "https://cdn.example.com/thumb.png")
    val thumbnailUrl: String?,
    @Schema(description = "생성일시", example = "2026-03-15T09:30:00Z")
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
@Schema(description = "AI 품질 분석 점수")
data class QualityScoreResult(
    @Schema(description = "전체 품질 점수 (0.0~1.0)", example = "0.88")
    val score: Double,
    @Schema(description = "항목별 점수", example = "{\"structure\": 0.9, \"clarity\": 0.85}")
    val breakdown: Map<String, Double>,
)

/** 마켓 스킬 상세 결과 */
@Schema(description = "마켓 스킬 상세 정보")
data class MarketSkillDetailResult(
    @Schema(description = "스킬 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    val id: UUID,
    @Schema(description = "스킬 제목", example = "Code Review Assistant")
    val title: String,
    @Schema(description = "스킬 설명", example = "AI 기반 코드 리뷰 어시스턴트")
    val description: String,
    @Schema(description = "작성자 ID", example = "660e8400-e29b-41d4-a716-446655440000")
    val authorId: UUID,
    @Schema(description = "작성자 닉네임", example = "CraftMaster")
    val authorNickname: String?,
    @Schema(description = "카테고리명", example = "Prompt Engineering")
    val categoryName: String?,
    @Schema(description = "태그 목록", example = "[\"code-review\", \"quality\"]")
    val tags: List<String>,
    @Schema(description = "버전", example = "1.2.0")
    val version: String,
    @Schema(description = "라이선스", example = "FREE_OPEN")
    val license: String,
    @Schema(description = "SKILL.md 원문")
    val skillMd: String?,
    @Schema(description = "AI 품질 점수")
    val qualityScore: QualityScoreResult?,
    @Schema(description = "평균 평점", example = "4.5")
    val avgRating: Double,
    @Schema(description = "리뷰 수", example = "12")
    val reviewCount: Int,
    @Schema(description = "다운로드 수", example = "156")
    val downloadCount: Int,
    @Schema(description = "썸네일 URL", example = "https://cdn.example.com/thumb.png")
    val thumbnailUrl: String?,
    @Schema(description = "생성일시", example = "2026-03-15T09:30:00Z")
    val createdAt: Instant,
    @Schema(description = "수정일시", example = "2026-03-20T14:00:00Z")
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

/** 자동완성 결과 */
@Schema(description = "검색 자동완성 제안")
data class AutocompleteResult(
    @Schema(description = "스킬 제목", example = "Code Review Assistant")
    val title: String,
    @Schema(description = "스킬 ID", example = "550e8400-e29b-41d4-a716-446655440000")
    val skillId: UUID,
)
