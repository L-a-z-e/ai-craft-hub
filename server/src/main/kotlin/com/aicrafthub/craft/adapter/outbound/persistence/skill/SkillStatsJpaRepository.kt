package com.aicrafthub.craft.adapter.outbound.persistence.skill

import org.springframework.data.jpa.repository.JpaRepository

/**
 * skill_stats JPA Repository. PK = skill_id(Long).
 */
interface SkillStatsJpaRepository : JpaRepository<SkillStatsJpaEntity, Long>
