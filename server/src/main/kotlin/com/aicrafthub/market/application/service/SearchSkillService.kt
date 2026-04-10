package com.aicrafthub.market.application.service

import com.aicrafthub.common.adapter.config.CacheConfig
import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.market.application.dto.AutocompleteResult
import com.aicrafthub.market.application.dto.MarketSkillDetailResult
import com.aicrafthub.market.application.dto.SearchSkillCommand
import com.aicrafthub.market.application.dto.SearchSkillItemResult
import com.aicrafthub.market.application.dto.SearchSkillResult
import com.aicrafthub.market.application.port.inbound.SearchSkillUseCase
import com.aicrafthub.market.application.port.outbound.SearchPort
import com.aicrafthub.market.domain.model.shared.MarketErrorCode
import com.aicrafthub.market.domain.model.SearchCriteria
import com.aicrafthub.market.domain.model.SortOption
import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional(readOnly = true)
class SearchSkillService(
    private val searchPort: SearchPort,
) : SearchSkillUseCase {
    override fun search(command: SearchSkillCommand): SearchSkillResult {
        val criteria =
            SearchCriteria(
                query = command.query?.trim()?.takeIf { it.isNotBlank() },
                categoryId = command.categoryId,
                tags = command.tags,
                license = command.license,
                sort = parseSortOption(command.sort),
                page = command.page,
                size = command.size,
            )
        val result = searchPort.search(criteria)
        return SearchSkillResult(
            items = result.items.map { SearchSkillItemResult.from(it) },
            page = command.page,
            size = command.size,
            totalElements = result.totalElements,
            totalPages = result.totalPages,
        )
    }

    @Cacheable(cacheNames = [CacheConfig.SKILL_DETAIL], key = "#skillId")
    override fun getDetail(skillId: UUID): MarketSkillDetailResult {
        val detail =
            searchPort.findPublishedById(skillId)
                ?: throw BusinessException(MarketErrorCode.SKILL_NOT_PUBLISHED)
        return MarketSkillDetailResult.from(detail)
    }

    override fun autocomplete(
        query: String,
        limit: Int,
    ): List<AutocompleteResult> {
        val trimmed = query.trim()
        if (trimmed.isBlank()) return emptyList()
        return searchPort
            .autocomplete(trimmed, limit.coerceIn(1, 10))
            .map { AutocompleteResult(title = it.title, skillId = it.skillId) }
    }

    private fun parseSortOption(sort: String): SortOption =
        runCatching { SortOption.valueOf(sort.uppercase()) }
            .getOrDefault(SortOption.NEWEST)
}
