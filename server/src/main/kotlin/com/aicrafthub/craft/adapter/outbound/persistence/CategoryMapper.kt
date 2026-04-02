package com.aicrafthub.craft.adapter.outbound.persistence

import com.aicrafthub.craft.domain.model.Category
import com.aicrafthub.craft.domain.model.CategoryId

/**
 * 카테고리 JPA 엔티티를 도메인 모델로 변환한다.
 */
fun CategoryJpaEntity.toDomain(): Category =
    Category(
        id = CategoryId(id),
        name = name,
        slug = slug,
        description = description,
        parentId = parentId?.let { CategoryId(it) },
        orderIndex = orderIndex,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )

/**
 * 카테고리 도메인 모델을 JPA 엔티티로 변환한다.
 */
fun Category.toJpaEntity(): CategoryJpaEntity =
    CategoryJpaEntity(
        id = id.value,
        name = name,
        slug = slug,
        description = description,
        parentId = parentId?.value,
        orderIndex = orderIndex,
        createdAt = createdAt,
        updatedAt = updatedAt,
    )
