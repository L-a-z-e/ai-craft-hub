package com.aicrafthub.market.application.service.similar

import com.aicrafthub.common.adapter.config.CacheConfig
import com.aicrafthub.market.application.dto.similar.SimilarSkillItemResult
import com.aicrafthub.market.application.port.inbound.similar.GetSimilarSkillsUseCase
import com.aicrafthub.market.application.port.outbound.similar.SimilarSkillPort
import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * 유사 스킬 조회 서비스.
 */
@Service
@Transactional(readOnly = true)
class GetSimilarSkillsService(
    private val similarSkillPort: SimilarSkillPort,
) : GetSimilarSkillsUseCase {
    @Cacheable(cacheNames = [CacheConfig.SIMILAR_SKILLS], key = "#skillId + '-' + #limit")
    override fun getSimilarSkills(
        skillId: UUID,
        limit: Int,
    ): List<SimilarSkillItemResult> =
        similarSkillPort
            .findSimilarSkills(skillId, limit)
            .map { SimilarSkillItemResult.from(it) }
}
