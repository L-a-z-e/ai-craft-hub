package com.aicrafthub.market.application.port.outbound.search

import com.aicrafthub.market.domain.model.search.MarketSkillSummary
import com.aicrafthub.market.domain.model.search.SearchCriteria
import java.time.Instant
import java.util.UUID

/**
 * 마켓 검색 Output Port.
 * OpenSearch 어댑터(Primary) 또는 PgSearchAdapter(Fallback) 구현.
 */
interface SearchPort {
    /** PUBLISHED 스킬 검색 */
    fun search(criteria: SearchCriteria): SearchResult

    /** PUBLISHED 스킬 단건 상세 조회 */
    fun findPublishedById(skillId: UUID): MarketSkillDetail?

    /** 검색 자동완성 제안 */
    fun autocomplete(
        query: String,
        limit: Int = 5,
    ): List<AutocompleteSuggestion>
}

/** 자동완성 제안 항목 */
data class AutocompleteSuggestion(
    val title: String,
    val skillId: UUID,
)

data class SearchResult(
    val items: List<MarketSkillSummary>,
    val totalElements: Long,
    val totalPages: Int,
)

/**
 * 마켓 상세 조회 결과. 컴포넌트 목록은 기존 craft 공개 API 활용.
 */
data class MarketSkillDetail(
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
    val skillMd: String?,
    val qualityScore: QualityScoreData?,
    val avgRating: Double,
    val reviewCount: Int,
    val downloadCount: Int,
    val thumbnailUrl: String?,
    val createdAt: Instant,
    val updatedAt: Instant,
)

/** 품질 점수 데이터 (도메인 모델 의존 없는 DTO) */
data class QualityScoreData(
    val score: Double,
    val breakdown: Map<String, Double>,
)
