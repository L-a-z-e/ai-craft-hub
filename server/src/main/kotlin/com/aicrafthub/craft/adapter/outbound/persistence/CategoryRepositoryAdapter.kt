package com.aicrafthub.craft.adapter.outbound.persistence

import com.aicrafthub.common.adapter.config.CacheConfig
import com.aicrafthub.craft.application.port.outbound.CategoryRepository
import com.aicrafthub.craft.domain.model.Category
import com.aicrafthub.craft.domain.model.CategoryId
import org.springframework.cache.annotation.Cacheable
import org.springframework.stereotype.Repository

/**
 * 카테고리 저장소 Adapter. CategoryRepository 포트를 구현한다.
 * JPA Entity 레벨에서 캐싱하고 도메인 변환은 캐시 이후에 수행한다.
 */
@Repository
class CategoryRepositoryAdapter(
    private val jpaRepository: CategoryJpaRepository,
) : CategoryRepository {
    override fun findAll(): List<Category> = findAllEntities().map { it.toDomain() }

    override fun findById(id: CategoryId): Category? =
        jpaRepository
            .findById(id.value)
            .orElse(null)
            ?.toDomain()

    override fun findByIds(ids: Set<CategoryId>): List<Category> =
        jpaRepository
            .findAllById(ids.map { it.value })
            .map { it.toDomain() }

    /**
     * JPA Entity 레벨에서 캐싱. Entity는 기본 생성자가 있어 Jackson 역직렬화 가능.
     */
    @Cacheable(cacheNames = [CacheConfig.CATEGORIES])
    fun findAllEntities(): List<CategoryJpaEntity> = jpaRepository.findAll()
}
