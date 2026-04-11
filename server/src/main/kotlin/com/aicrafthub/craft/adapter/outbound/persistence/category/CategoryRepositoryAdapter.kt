package com.aicrafthub.craft.adapter.outbound.persistence.category

import com.aicrafthub.common.adapter.config.CacheConfig
import com.aicrafthub.craft.application.port.outbound.category.CategoryRepository
import com.aicrafthub.craft.domain.model.category.Category
import com.aicrafthub.craft.domain.model.shared.CategoryId
import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Repository

/**
 * 카테고리 저장소 Adapter. CategoryRepository 포트를 구현한다.
 * JPA Entity 레벨에서 캐싱하고 도메인 변환은 캐시 이후에 수행한다.
 */
@Repository
class CategoryRepositoryAdapter(
    private val jpaRepository: CategoryJpaRepository,
    private val categoryMapper: CategoryMapper,
) : CategoryRepository {
    override fun findAll(): List<Category> {
        val entities = findAllEntities()
        // parentId(Long) → publicId(UUID)를 메모리에서 조회
        val idToPublicId = entities.associate { it.id to CategoryId(it.publicId) }
        return entities.map { entity ->
            with(categoryMapper) { entity.toDomain(parentPublicId = entity.parentId?.let { pid -> idToPublicId[pid] }) }
        }
    }

    override fun findById(id: CategoryId): Category? {
        val entity = jpaRepository.findByPublicId(id.value) ?: return null
        val parentCategoryId =
            entity.parentId?.let { pid ->
                jpaRepository.findById(pid).orElse(null)?.let { CategoryId(it.publicId) }
            }
        return with(categoryMapper) { entity.toDomain(parentPublicId = parentCategoryId) }
    }

    override fun findByIds(ids: Set<CategoryId>): List<Category> {
        val entities = jpaRepository.findAllByPublicIdIn(ids.map { it.value })
        val parentInternalIds = entities.mapNotNull { it.parentId }.toSet()
        val parentEntities =
            if (parentInternalIds.isNotEmpty()) {
                jpaRepository.findAllById(parentInternalIds).associate { it.id to CategoryId(it.publicId) }
            } else {
                emptyMap()
            }
        return entities.map { entity ->
            with(categoryMapper) {
                entity.toDomain(
                    parentPublicId =
                        entity.parentId?.let { pid ->
                            parentEntities[pid]
                        },
                )
            }
        }
    }

    /**
     * JPA Entity 레벨에서 캐싱. Entity는 기본 생성자가 있어 Jackson 역직렬화 가능.
     */
    @Cacheable(cacheNames = [CacheConfig.CATEGORIES])
    fun findAllEntities(): List<CategoryJpaEntity> = jpaRepository.findAll()
}
