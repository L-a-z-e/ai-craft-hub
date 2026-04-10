package com.aicrafthub.craft.application.port.outbound.category

import com.aicrafthub.craft.domain.model.category.Category
import com.aicrafthub.craft.domain.model.shared.CategoryId

/**
 * 카테고리 저장소. Adapter가 구현한다.
 */
interface CategoryRepository {
    fun findAll(): List<Category>

    fun findById(id: CategoryId): Category?

    fun findByIds(ids: Set<CategoryId>): List<Category>
}
