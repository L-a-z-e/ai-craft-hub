package com.aicrafthub.market.application.port.inbound.similar

import com.aicrafthub.market.application.dto.similar.SimilarSkillItemResult
import java.util.UUID

/**
 * 유사 스킬 조회 UseCase.
 */
interface GetSimilarSkillsUseCase {
    fun getSimilarSkills(
        skillId: UUID,
        limit: Int = 5,
    ): List<SimilarSkillItemResult>
}
