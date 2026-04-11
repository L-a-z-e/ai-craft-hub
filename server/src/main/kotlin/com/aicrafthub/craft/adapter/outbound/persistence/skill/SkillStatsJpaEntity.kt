package com.aicrafthub.craft.adapter.outbound.persistence.skill

import jakarta.persistence.Column
import jakarta.persistence.Entity
import jakarta.persistence.Id
import jakarta.persistence.Table
import jakarta.persistence.Transient
import org.springframework.data.domain.Persistable
import java.math.BigDecimal
import java.time.Instant

/**
 * skill_stats 테이블 JPA Entity.
 * PK = skill_id (BIGINT), @GeneratedValue 없음 — 1:1 관계.
 *
 * 수동 PK 엔티티는 Spring Data JPA가 isNew()=false로 판단해 항상 merge를 호출한다.
 * Persistable<Long>을 구현해 신규/기존 여부를 명시적으로 제어한다.
 */
@Entity
@Table(name = "skill_stats")
class SkillStatsJpaEntity(
    @Id
    @Column(name = "skill_id")
    val skillId: Long,
    @Column(name = "avg_rating", nullable = false, columnDefinition = "numeric(3,2)")
    val avgRating: BigDecimal = BigDecimal.ZERO,
    @Column(name = "review_count", nullable = false)
    val reviewCount: Int = 0,
    @Column(name = "download_count", nullable = false)
    val downloadCount: Int = 0,
    @Column(name = "view_count", nullable = false)
    val viewCount: Int = 0,
    @Column(name = "updated_at", nullable = false)
    val updatedAt: Instant = Instant.now(),
    /** 신규 생성 시 true — save() 후 false로 전환됨 */
    @Transient
    private val isNew: Boolean = false,
) : Persistable<Long> {
    override fun getId(): Long = skillId

    override fun isNew(): Boolean = isNew
}
