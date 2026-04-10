package com.aicrafthub.craft.application.port.inbound.skill

import com.aicrafthub.craft.application.dto.skill.SkillSummaryResult
import java.util.UUID

/**
 * 내 스킬 목록을 페이지네이션으로 조회한다.
 */
interface ListMySkillsUseCase {
    fun listByAuthor(
        authorId: UUID,
        status: String?,
        page: Int,
        size: Int,
    ): PagedSkillResult
}

/**
 * 페이지네이션된 스킬 목록 결과.
 */
data class PagedSkillResult(
    val items: List<SkillSummaryResult>,
    val page: Int,
    val size: Int,
    val totalElements: Long,
    val totalPages: Int,
)
