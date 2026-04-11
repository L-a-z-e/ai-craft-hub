package com.aicrafthub.craft.adapter.outbound.persistence.category

import com.aicrafthub.craft.domain.model.category.Category
import com.aicrafthub.craft.domain.model.shared.CategoryId
import org.springframework.stereotype.Component

/**
 * 카테고리 JPA 엔티티 ↔ 도메인 모델 변환.
 */
@Component
class CategoryMapper {
    /**
     * JPA 엔티티를 도메인 모델로 변환한다.
     * parentPublicId: categories.id(Long) → categories.public_id(UUID) 조회 결과 (Adapter에서 전달)
     */
    fun CategoryJpaEntity.toDomain(parentPublicId: CategoryId? = null): Category =
        Category(
            id = CategoryId(publicId),
            internalId = id,
            name = name,
            slug = slug,
            description = description,
            parentId = parentPublicId,
            orderIndex = orderIndex,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )

    /**
     * 도메인 모델을 JPA 엔티티로 변환한다.
     * parentInternalId: categories.public_id(UUID) → categories.id(Long) 조회 결과 (Adapter에서 전달)
     */
    fun Category.toJpaEntity(parentInternalId: Long? = null): CategoryJpaEntity =
        CategoryJpaEntity(
            id = internalId,
            publicId = id.value,
            name = name,
            slug = slug,
            description = description,
            parentId = parentInternalId,
            orderIndex = orderIndex,
            createdAt = createdAt,
            updatedAt = updatedAt,
        )
}
