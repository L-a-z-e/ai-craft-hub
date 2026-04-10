package com.aicrafthub.craft.adapter.outbound.persistence.skill

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.GeneratedValue
import jakarta.persistence.GenerationType
import jakarta.persistence.Id
import jakarta.persistence.Table
import java.math.BigDecimal
import java.time.Instant
import java.util.UUID

/**
 * 스킬 JPA 엔티티.
 * V39 이후: avg_rating, review_count, download_count → skill_stats 테이블
 *           quality_score → skill_quality_scores 테이블
 *           price: NUMERIC(10,0) 원화 정수
 */
@Entity
@Table(name = "skills")
class SkillJpaEntity(
    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    val id: Long = 0L,
    @Column(name = "public_id", nullable = false, unique = true)
    val publicId: UUID = UUID.randomUUID(),
    @Column(name = "author_id", nullable = false)
    val authorId: Long,
    @Column(nullable = false, length = 200)
    val title: String,
    @Column(nullable = false, columnDefinition = "TEXT")
    val description: String,
    @Column(name = "category_id")
    val categoryId: Long? = null,
    @Column(nullable = false, length = 20)
    val version: String,
    @Column(nullable = false, length = 20)
    val status: String,
    @Column(nullable = false, length = 30)
    val license: String,
    @Column(name = "skill_md", columnDefinition = "TEXT")
    val skillMd: String? = null,
    @Column(name = "price", columnDefinition = "numeric(10,0)")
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
