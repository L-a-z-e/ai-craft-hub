package com.aicrafthub.craft.adapter.outbound.persistence

import org.springframework.data.jpa.repository.JpaRepository

/**
 * skill_quality_scores JPA Repository. PK = skill_id(Long).
 */
interface SkillQualityScoreJpaRepository : JpaRepository<SkillQualityScoreJpaEntity, Long>
