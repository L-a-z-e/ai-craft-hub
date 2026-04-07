package com.aicrafthub.lab.adapter.outbound.persistence

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ExperimentJpaRepository : JpaRepository<ExperimentJpaEntity, UUID>

interface ExperimentVariantJpaRepository : JpaRepository<ExperimentVariantJpaEntity, UUID> {
    fun findByExperimentId(experimentId: UUID): List<ExperimentVariantJpaEntity>

    fun findByExperimentIdIn(experimentIds: List<UUID>): List<ExperimentVariantJpaEntity>
}

interface ExperimentImpressionJpaRepository : JpaRepository<ExperimentImpressionJpaEntity, UUID>
