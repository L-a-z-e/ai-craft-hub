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
 * skill_quality_scores 테이블 JPA Entity.
 * PK = skill_id (BIGINT), @GeneratedValue 없음 — 1:1 관계.
 *
 * Persistable<Long>을 구현해 신규/기존 여부를 명시적으로 제어한다.
 */
@Entity
@Table(name = "skill_quality_scores")
class SkillQualityScoreJpaEntity(
    @Id
    @Column(name = "skill_id")
    val skillId: Long,
    @Column(name = "overall_score", columnDefinition = "numeric(5,2)")
    val overallScore: BigDecimal? = null,
    @Column(columnDefinition = "numeric(5,2)")
    val completeness: BigDecimal? = null,
    @Column(columnDefinition = "numeric(5,2)")
    val structure: BigDecimal? = null,
    @Column(columnDefinition = "numeric(5,2)")
    val clarity: BigDecimal? = null,
    @Column(columnDefinition = "numeric(5,2)")
    val reusability: BigDecimal? = null,
    @Column(name = "best_practices", columnDefinition = "numeric(5,2)")
    val bestPractices: BigDecimal? = null,
    @Column(length = 5000)
    val reasoning: String? = null,
    @Column(name = "analyzed_at")
    val analyzedAt: Instant? = null,
    @Column(name = "model_version", length = 50)
    val modelVersion: String? = null,
    /** 신규 생성 시 true — save() 후 false로 전환됨 */
    @Transient
    private val isNew: Boolean = false,
) : Persistable<Long> {
    override fun getId(): Long = skillId

    override fun isNew(): Boolean = isNew
}
