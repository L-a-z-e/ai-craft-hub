package com.aicrafthub.craft.adapter.outbound.persistence.category

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface CategoryJpaRepository : JpaRepository<CategoryJpaEntity, Long> {
    fun findByPublicId(publicId: UUID): CategoryJpaEntity?

    fun findAllByPublicIdIn(publicIds: Collection<UUID>): List<CategoryJpaEntity>
}
