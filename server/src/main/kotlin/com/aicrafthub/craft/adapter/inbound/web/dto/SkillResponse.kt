package com.aicrafthub.craft.adapter.inbound.web.dto

import com.aicrafthub.craft.application.dto.ExportResult
import com.aicrafthub.craft.application.dto.QualityScoreResult
import com.aicrafthub.craft.application.dto.SkillComponentResult
import com.aicrafthub.craft.application.dto.SkillResult
import com.aicrafthub.craft.application.dto.SkillSummaryResult
import com.aicrafthub.craft.application.dto.SkillVersionResult
import com.aicrafthub.craft.application.dto.UploadUrlResult
import com.aicrafthub.craft.application.port.inbound.PagedSkillResult
import com.aicrafthub.craft.domain.model.Category
import io.swagger.v3.oas.annotations.media.Schema
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

@Schema(description = "스킬 상세 응답")
data class SkillResponse(
    @field:Schema(description = "스킬 ID")
    val id: UUID,
    @field:Schema(description = "작성자 ID")
    val authorId: UUID,
    @field:Schema(description = "제목")
    val title: String,
    @field:Schema(description = "설명")
    val description: String,
    @field:Schema(description = "카테고리 ID")
    val categoryId: UUID?,
    @field:Schema(description = "태그 목록")
    val tags: List<String>,
    @field:Schema(description = "버전")
    val version: String,
    @field:Schema(description = "상태")
    val status: String,
    @field:Schema(description = "라이선스")
    val license: String,
    @field:Schema(description = "SKILL.md 원본")
    val skillMd: String?,
    @field:Schema(description = "품질 점수")
    val qualityScore: QualityScoreResponse?,
    @field:Schema(description = "평균 평점")
    val avgRating: Double,
    @field:Schema(description = "리뷰 수")
    val reviewCount: Int,
    @field:Schema(description = "다운로드 수")
    val downloadCount: Int,
    @field:Schema(description = "가격 (null = 무료)")
    val price: BigDecimal?,
    @field:Schema(description = "미리보기 콘텐츠")
    val previewContent: String?,
    @field:Schema(description = "썸네일 URL")
    val thumbnailUrl: String?,
    @field:Schema(description = "컴포넌트 목록")
    val components: List<SkillComponentResponse> = emptyList(),
    @field:Schema(description = "생성일시")
    val createdAt: Instant,
    @field:Schema(description = "수정일시")
    val updatedAt: Instant,
) {
    companion object {
        fun from(result: SkillResult): SkillResponse =
            SkillResponse(
                id = result.id,
                authorId = result.authorId,
                title = result.title,
                description = result.description,
                categoryId = result.categoryId,
                tags = result.tags,
                version = result.version,
                status = result.status,
                license = result.license,
                skillMd = result.skillMd,
                qualityScore = result.qualityScore?.let { QualityScoreResponse.from(it) },
                avgRating = result.avgRating,
                reviewCount = result.reviewCount,
                downloadCount = result.downloadCount,
                price = result.price,
                previewContent = result.previewContent,
                thumbnailUrl = result.thumbnailUrl,
                components = result.components.map { SkillComponentResponse.from(it) },
                createdAt = result.createdAt,
                updatedAt = result.updatedAt,
            )
    }
}

@Schema(description = "품질 점수 응답")
data class QualityScoreResponse(
    @field:Schema(description = "총점 (0.0~1.0)")
    val score: Double,
    @field:Schema(description = "세부 점수")
    val breakdown: Map<String, Double>,
) {
    companion object {
        fun from(result: QualityScoreResult): QualityScoreResponse =
            QualityScoreResponse(
                score = result.score,
                breakdown = result.breakdown,
            )
    }
}

@Schema(description = "스킬 요약 응답 (목록용)")
data class SkillSummaryResponse(
    @field:Schema(description = "스킬 ID")
    val id: UUID,
    @field:Schema(description = "제목")
    val title: String,
    @field:Schema(description = "설명")
    val description: String,
    @field:Schema(description = "상태")
    val status: String,
    @field:Schema(description = "버전")
    val version: String,
    @field:Schema(description = "카테고리명")
    val categoryName: String?,
    @field:Schema(description = "평균 평점")
    val avgRating: Double,
    @field:Schema(description = "썸네일 URL")
    val thumbnailUrl: String?,
    @field:Schema(description = "생성일시")
    val createdAt: Instant,
    @field:Schema(description = "수정일시")
    val updatedAt: Instant,
) {
    companion object {
        fun from(result: SkillSummaryResult): SkillSummaryResponse =
            SkillSummaryResponse(
                id = result.id,
                title = result.title,
                description = result.description,
                status = result.status,
                version = result.version,
                categoryName = result.categoryName,
                avgRating = result.avgRating,
                thumbnailUrl = result.thumbnailUrl,
                createdAt = result.createdAt,
                updatedAt = result.updatedAt,
            )
    }
}

@Schema(description = "페이지네이션된 스킬 목록 응답")
data class PagedSkillResponse(
    @field:Schema(description = "스킬 목록")
    val items: List<SkillSummaryResponse>,
    @field:Schema(description = "현재 페이지")
    val page: Int,
    @field:Schema(description = "페이지 크기")
    val size: Int,
    @field:Schema(description = "전체 요소 수")
    val totalElements: Long,
    @field:Schema(description = "전체 페이지 수")
    val totalPages: Int,
) {
    companion object {
        fun from(result: PagedSkillResult): PagedSkillResponse =
            PagedSkillResponse(
                items = result.items.map { SkillSummaryResponse.from(it) },
                page = result.page,
                size = result.size,
                totalElements = result.totalElements,
                totalPages = result.totalPages,
            )
    }
}

@Schema(description = "스킬 버전 응답")
data class SkillVersionResponse(
    @field:Schema(description = "버전 ID")
    val id: UUID,
    @field:Schema(description = "버전 번호")
    val version: String,
    @field:Schema(description = "변경 로그")
    val changelog: String?,
    @field:Schema(description = "생성일시")
    val createdAt: Instant,
) {
    companion object {
        fun from(result: SkillVersionResult): SkillVersionResponse =
            SkillVersionResponse(
                id = result.id,
                version = result.version,
                changelog = result.changelog,
                createdAt = result.createdAt,
            )
    }
}

@Schema(description = "스킬 컴포넌트 응답")
data class SkillComponentResponse(
    @field:Schema(description = "컴포넌트 ID")
    val id: UUID,
    @field:Schema(description = "컴포넌트 유형")
    val type: String,
    @field:Schema(description = "내용")
    val content: String,
    @field:Schema(description = "정렬 순서")
    val orderIndex: Int,
) {
    companion object {
        fun from(result: SkillComponentResult): SkillComponentResponse =
            SkillComponentResponse(
                id = result.id,
                type = result.type,
                content = result.content,
                orderIndex = result.orderIndex,
            )
    }
}

@Schema(description = "카테고리 응답")
data class CategoryResponse(
    @field:Schema(description = "카테고리 ID")
    val id: UUID,
    @field:Schema(description = "카테고리명")
    val name: String,
    @field:Schema(description = "슬러그")
    val slug: String,
    @field:Schema(description = "설명")
    val description: String?,
    @field:Schema(description = "상위 카테고리 ID")
    val parentId: UUID?,
    @field:Schema(description = "정렬 순서")
    val orderIndex: Int,
) {
    companion object {
        fun from(category: Category): CategoryResponse =
            CategoryResponse(
                id = category.id.value,
                name = category.name,
                slug = category.slug,
                description = category.description,
                parentId = category.parentId?.value,
                orderIndex = category.orderIndex,
            )
    }
}

@Schema(description = "파일 업로드 URL 응답")
data class UploadUrlResponse(
    @field:Schema(description = "업로드 pre-signed URL")
    val uploadUrl: String,
    @field:Schema(description = "파일 접근 URL")
    val fileUrl: String,
    @field:Schema(description = "URL 만료 시간 (초)")
    val expiresInSeconds: Long,
) {
    companion object {
        fun from(result: UploadUrlResult): UploadUrlResponse =
            UploadUrlResponse(
                uploadUrl = result.uploadUrl,
                fileUrl = result.fileUrl,
                expiresInSeconds = result.expiresInSeconds,
            )
    }
}

@Schema(description = "스킬 익스포트 응답")
data class ExportResponse(
    @field:Schema(description = "SKILL.md 내용")
    val content: String,
    @field:Schema(description = "파일명")
    val fileName: String,
) {
    companion object {
        fun from(result: ExportResult): ExportResponse =
            ExportResponse(
                content = result.content,
                fileName = result.fileName,
            )
    }
}
