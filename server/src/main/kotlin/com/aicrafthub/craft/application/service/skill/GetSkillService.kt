package com.aicrafthub.craft.application.service.skill

import com.aicrafthub.craft.application.dto.skill.SkillResult
import com.aicrafthub.craft.application.dto.skill.SkillSummaryResult
import com.aicrafthub.craft.application.dto.skill.SkillVersionResult
import com.aicrafthub.craft.application.port.inbound.skill.GetSkillUseCase
import com.aicrafthub.craft.application.port.inbound.skill.ListMySkillsUseCase
import com.aicrafthub.craft.application.port.inbound.skill.PagedSkillResult
import com.aicrafthub.craft.application.port.inbound.version.GetVersionsUseCase
import com.aicrafthub.craft.application.port.outbound.category.CategoryRepository
import com.aicrafthub.craft.application.port.outbound.component.SkillComponentRepository
import com.aicrafthub.craft.application.port.outbound.skill.SkillRepository
import com.aicrafthub.craft.application.port.outbound.version.SkillVersionRepository
import com.aicrafthub.craft.domain.exception.InvalidComponentException
import com.aicrafthub.craft.domain.exception.SkillNotFoundException
import com.aicrafthub.craft.domain.exception.SkillPermissionDeniedException
import com.aicrafthub.craft.domain.model.category.Category
import com.aicrafthub.craft.domain.model.shared.CategoryId
import com.aicrafthub.craft.domain.model.shared.SkillId
import com.aicrafthub.craft.domain.model.shared.SkillStatus
import com.aicrafthub.craft.domain.model.skill.Skill
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

/**
 * 스킬 조회 서비스. 읽기 전용 트랜잭션으로 동작한다.
 */
@Service
@Transactional(readOnly = true)
class GetSkillService(
    private val skillRepository: SkillRepository,
    private val skillComponentRepository: SkillComponentRepository,
    private val skillVersionRepository: SkillVersionRepository,
    private val categoryRepository: CategoryRepository,
) : GetSkillUseCase,
    ListMySkillsUseCase,
    GetVersionsUseCase {
    override fun getById(skillId: UUID): SkillResult {
        val skill =
            skillRepository.findById(SkillId(skillId))
                ?: throw SkillNotFoundException(skillId.toString())

        if (skill.status != SkillStatus.PUBLISHED) {
            throw SkillNotFoundException(skillId.toString())
        }

        val components = skillComponentRepository.findBySkillId(skill.id)
        return SkillResult.from(skill, components)
    }

    override fun getByIdForOwner(
        skillId: UUID,
        authorId: UUID,
    ): SkillResult {
        val skill =
            skillRepository.findById(SkillId(skillId))
                ?: throw SkillNotFoundException(skillId.toString())

        if (skill.authorId != authorId) {
            throw SkillPermissionDeniedException(skillId.toString())
        }

        val components = skillComponentRepository.findBySkillId(skill.id)
        return SkillResult.from(skill, components)
    }

    override fun listByAuthor(
        authorId: UUID,
        status: String?,
        page: Int,
        size: Int,
    ): PagedSkillResult {
        val skillStatus =
            status?.let {
                runCatching { SkillStatus.valueOf(it) }
                    .getOrElse { throw InvalidComponentException("유효하지 않은 상태: $status") }
            }
        val result = skillRepository.findByAuthorId(authorId, skillStatus, page, size)

        val categoryIds = result.items.mapNotNull { it.categoryId }.toSet()
        val categoryMap =
            if (categoryIds.isNotEmpty()) {
                categoryRepository.findByIds(categoryIds).associateBy { it.id }
            } else {
                emptyMap()
            }

        val items = result.items.map { skill -> toSummary(skill, categoryMap) }
        return PagedSkillResult(
            items = items,
            page = page,
            size = size,
            totalElements = result.totalElements,
            totalPages = result.totalPages,
        )
    }

    override fun getVersions(skillId: UUID): List<SkillVersionResult> {
        val versions = skillVersionRepository.findBySkillId(SkillId(skillId))
        return versions.map { SkillVersionResult.from(it) }
    }

    private fun toSummary(
        skill: Skill,
        categoryMap: Map<CategoryId, Category>,
    ): SkillSummaryResult {
        val categoryName = skill.categoryId?.let { categoryMap[it]?.name }
        return SkillSummaryResult(
            id = skill.id.value,
            title = skill.title,
            description = skill.description,
            status = skill.status.name,
            version = skill.version.value,
            categoryName = categoryName,
            avgRating = skill.avgRating,
            thumbnailUrl = skill.thumbnailUrl,
            createdAt = skill.createdAt,
            updatedAt = skill.updatedAt,
        )
    }
}
