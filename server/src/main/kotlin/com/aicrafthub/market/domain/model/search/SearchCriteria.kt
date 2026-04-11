package com.aicrafthub.market.domain.model.search

import java.util.UUID

/**
 * 마켓 검색 조건. PUBLISHED 상태 스킬만 대상.
 */
data class SearchCriteria(
    val query: String? = null,
    val categoryId: UUID? = null,
    val tags: List<String> = emptyList(),
    val license: String? = null,
    val sort: SortOption = SortOption.NEWEST,
    val page: Int = 0,
    val size: Int = 20,
) {
    init {
        require(page >= 0) { "page must be non-negative" }
        require(size in 1..100) { "size must be between 1 and 100" }
    }
}
