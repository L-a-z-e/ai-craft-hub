package com.aicrafthub.craft.domain.model.category

import com.aicrafthub.common.domain.model.BaseEntity
import com.aicrafthub.craft.domain.model.shared.CategoryId
import java.time.Instant

/**
 * 스킬 카테고리.
 */
class Category(
    id: CategoryId,
    val internalId: Long = 0L,
    val name: String,
    val slug: String,
    val description: String? = null,
    val parentId: CategoryId? = null,
    val orderIndex: Int = 0,
    createdAt: Instant = Instant.now(),
    updatedAt: Instant = Instant.now(),
) : BaseEntity<CategoryId>(id, createdAt, updatedAt)
