package com.aicrafthub.market.application.dto.search

import java.util.UUID

/** 마켓 검색 커맨드 */
data class SearchSkillCommand(
    val query: String? = null,
    val categoryId: UUID? = null,
    val tags: List<String> = emptyList(),
    val license: String? = null,
    val sort: String = "newest",
    val page: Int = 0,
    val size: Int = 20,
)
