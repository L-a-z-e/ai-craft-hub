package com.aicrafthub.craft.adapter.outbound.persistence

import com.aicrafthub.craft.application.port.outbound.CategoryRepository
import com.aicrafthub.craft.domain.model.Category
import com.aicrafthub.craft.domain.model.CategoryId
import org.springframework.stereotype.Repository

/**
 * 카테고리 저장소 Adapter. CategoryRepository 포트를 구현한다.
 */
@Repository
class CategoryRepositoryAdapter(
    private val jpaRepository: CategoryJpaRepository,
) : CategoryRepository {
    override fun findAll(): List<Category> =
        jpaRepository
            .findAll()
            .map { it.toDomain() }

    override fun findById(id: CategoryId): Category? =
        jpaRepository
            .findById(id.value)
            .orElse(null)
            ?.toDomain()

    override fun findByIds(ids: Set<CategoryId>): List<Category> =
        jpaRepository
            .findAllById(ids.map { it.value })
            .map { it.toDomain() }
}
