package com.aicrafthub.craft.adapter.outbound.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.time.Instant
import java.util.UUID

/**
 * 카테고리 JPA 엔티티.
 */
@Entity
@Table(name = "categories")
class CategoryJpaEntity(
    @Id
    val id: UUID,
    @Column(nullable = false, length = 100)
    val name: String,
    @Column(nullable = false, unique = true, length = 100)
    val slug: String,
    @Column(columnDefinition = "TEXT")
    val description: String? = null,
    @Column(name = "parent_id")
    val parentId: UUID? = null,
    @Column(name = "order_index", nullable = false)
    val orderIndex: Int = 0,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
