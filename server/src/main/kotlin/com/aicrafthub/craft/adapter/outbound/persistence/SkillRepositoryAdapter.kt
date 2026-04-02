package com.aicrafthub.craft.adapter.outbound.persistence

import com.aicrafthub.craft.application.port.outbound.PagedResult
import com.aicrafthub.craft.application.port.outbound.SkillRepository
import com.aicrafthub.craft.domain.model.Skill
import com.aicrafthub.craft.domain.model.SkillId
import com.aicrafthub.craft.domain.model.SkillStatus
import jakarta.persistence.EntityManager
import org.springframework.data.domain.PageRequest
import org.springframework.data.domain.Sort
import org.springframework.stereotype.Repository
import java.util.UUID

/**
 * 스킬 저장소 Adapter. SkillRepository 포트를 구현한다.
 */
@Repository
class SkillRepositoryAdapter(
    private val jpaRepository: SkillJpaRepository,
    private val tagRepository: SkillTagJdbcRepository,
    private val entityManager: EntityManager,
) : SkillRepository {
    override fun save(skill: Skill): Skill {
        val entity = skill.toJpaEntity()
        val saved = jpaRepository.save(entity)
        entityManager.flush()
        tagRepository.saveTags(saved.id, skill.tags)
        val tags = tagRepository.findTagsBySkillId(saved.id)
        return saved.toDomain(tags)
    }

    override fun findById(id: SkillId): Skill? {
        val entity = jpaRepository.findById(id.value).orElse(null) ?: return null
        val tags = tagRepository.findTagsBySkillId(entity.id)
        return entity.toDomain(tags)
    }

    override fun findByIdAndAuthorId(
        id: SkillId,
        authorId: UUID,
    ): Skill? {
        val entity = jpaRepository.findByIdAndAuthorId(id.value, authorId) ?: return null
        val tags = tagRepository.findTagsBySkillId(entity.id)
        return entity.toDomain(tags)
    }

    override fun findByAuthorId(
        authorId: UUID,
        status: SkillStatus?,
        page: Int,
        size: Int,
    ): PagedResult<Skill> {
        val pageable = PageRequest.of(page, size, Sort.by(Sort.Direction.DESC, "createdAt"))
        val pageResult =
            if (status != null) {
                jpaRepository.findByAuthorIdAndStatus(authorId, status.name, pageable)
            } else {
                jpaRepository.findByAuthorId(authorId, pageable)
            }
        val items =
            pageResult.content.map { entity ->
                val tags = tagRepository.findTagsBySkillId(entity.id)
                entity.toDomain(tags)
            }
        return PagedResult(
            items = items,
            totalElements = pageResult.totalElements,
            totalPages = pageResult.totalPages,
        )
    }

    override fun delete(id: SkillId) {
        tagRepository.deleteBySkillId(id.value)
        jpaRepository.deleteById(id.value)
    }
}
