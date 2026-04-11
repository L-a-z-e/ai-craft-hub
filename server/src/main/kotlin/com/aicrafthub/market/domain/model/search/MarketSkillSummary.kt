package com.aicrafthub.market.domain.model.search

import java.time.Instant
import java.util.UUID

/**
 * 마켓 검색 결과 모델. craft 모듈 의존 없이 독립적으로 정의.
 */
data class MarketSkillSummary(
    val id: UUID,
    val title: String,
    val description: String,
    val authorId: UUID,
    val authorNickname: String?,
    val categoryId: UUID?,
    val categoryName: String?,
    val tags: List<String>,
    val version: String,
    val license: String,
    val avgRating: Double,
    val reviewCount: Int,
    val downloadCount: Int,
    val thumbnailUrl: String?,
    val createdAt: Instant,
)
