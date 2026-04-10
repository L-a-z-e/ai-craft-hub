package com.aicrafthub.craft.application.port.outbound.skill

import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillStatus
import com.aicrafthub.craft.domain.model.skill.Skill
import java.util.UUID

/**
 * 스킬 저장소. Adapter(JPA 등)가 구현한다.
 */
interface SkillRepository {
    fun save(skill: Skill): Skill

    fun findById(id: SkillId): Skill?

    fun findByIdAndAuthorId(
        id: SkillId,
        authorId: UUID,
    ): Skill?

    fun findByAuthorId(
        authorId: UUID,
        status: SkillStatus?,
        page: Int,
        size: Int,
    ): PagedResult<Skill>

    fun delete(id: SkillId)
}

/**
 * 페이지네이션 결과 래퍼. Spring Data 의존을 피한다.
 */
data class PagedResult<T>(
    val items: List<T>,
    val totalElements: Long,
    val totalPages: Int,
)
