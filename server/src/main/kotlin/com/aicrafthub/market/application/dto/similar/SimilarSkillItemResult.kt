package com.aicrafthub.market.application.dto.similar

import com.aicrafthub.market.application.port.outbound.similar.SimilarSkillItem
import java.util.UUID

/** 유사 스킬 결과 항목 */
data class SimilarSkillItemResult(
    val id: UUID,
    val title: String,
    val description: String,
    val authorNickname: String?,
    val categoryName: String?,
    val tags: List<String>,
    val avgRating: Double,
    val reviewCount: Int,
    val thumbnailUrl: String?,
    val similarity: Double,
) {
    companion object {
        fun from(item: SimilarSkillItem): SimilarSkillItemResult =
            SimilarSkillItemResult(
                id = item.id,
                title = item.title,
                description = item.description,
                authorNickname = item.authorNickname,
                categoryName = item.categoryName,
                tags = item.tags,
                avgRating = item.avgRating,
                reviewCount = item.reviewCount,
                thumbnailUrl = item.thumbnailUrl,
                similarity = item.similarity,
            )
    }
}
