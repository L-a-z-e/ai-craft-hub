package com.aicrafthub.market.application.port.outbound.similar

import java.util.UUID

/**
 * 유사 스킬 검색 Output Port.
 * PGVector cosine similarity 기반 cross-module 검색.
 */
interface SimilarSkillPort {
    fun findSimilarSkills(
        skillId: UUID,
        limit: Int = 5,
    ): List<SimilarSkillItem>
}

/** 유사 스킬 검색 결과 항목 */
data class SimilarSkillItem(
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
)
