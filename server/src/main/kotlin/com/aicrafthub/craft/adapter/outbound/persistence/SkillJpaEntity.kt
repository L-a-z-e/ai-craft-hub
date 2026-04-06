package com.aicrafthub.craft.adapter.outbound.persistence

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import org.hibernate.annotations.JdbcTypeCode
import org.hibernate.type.SqlTypes
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/**
 * 스킬 JPA 엔티티.
 */
@Entity
@Table(name = "skills")
class SkillJpaEntity(
    @Id
    val id: UUID,
    @Column(name = "author_id", nullable = false)
    val authorId: UUID,
    @Column(nullable = false, length = 200)
    val title: String,
    @Column(nullable = false, columnDefinition = "TEXT")
    val description: String,
    @Column(name = "category_id")
    val categoryId: UUID? = null,
    @Column(nullable = false, length = 20)
    val version: String,
    @Column(nullable = false, length = 20)
    val status: String,
    @Column(nullable = false, length = 30)
    val license: String,
    @Column(name = "skill_md", columnDefinition = "TEXT")
    val skillMd: String? = null,
    @JdbcTypeCode(SqlTypes.JSON)
    @Column(name = "quality_score", columnDefinition = "jsonb")
    val qualityScore: String? = null,
    @Column(name = "avg_rating", nullable = false, columnDefinition = "numeric(3,2)")
    val avgRating: BigDecimal = BigDecimal.ZERO,
    @Column(name = "review_count", nullable = false)
    val reviewCount: Int = 0,
    @Column(name = "download_count", nullable = false)
    val downloadCount: Int = 0,
    @Column(name = "price", columnDefinition = "numeric(12,2)")
    val price: BigDecimal? = null,
    @Column(name = "preview_content", columnDefinition = "TEXT")
    val previewContent: String? = null,
    @Column(name = "thumbnail_url", length = 500)
    val thumbnailUrl: String? = null,
    @Column(name = "created_at", nullable = false, updatable = false)
    val createdAt: Instant = Instant.now(),
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
)
