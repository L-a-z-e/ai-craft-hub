package com.aicrafthub.market.application.port.inbound

import com.aicrafthub.market.application.dto.AutocompleteResult
import com.aicrafthub.market.application.dto.MarketSkillDetailResult
import com.aicrafthub.market.application.dto.SearchSkillCommand
import com.aicrafthub.market.application.dto.SearchSkillResult
import java.util.UUID

/** 마켓 스킬 검색 Input Port */
interface SearchSkillUseCase {
    /** 검색/필터/정렬 */
    fun search(command: SearchSkillCommand): SearchSkillResult

    /** 마켓 스킬 상세 조회 (PUBLISHED only) */
    fun getDetail(skillId: UUID): MarketSkillDetailResult

    /** 검색 자동완성 */
    fun autocomplete(
        query: String,
        limit: Int,
    ): List<AutocompleteResult>
}
