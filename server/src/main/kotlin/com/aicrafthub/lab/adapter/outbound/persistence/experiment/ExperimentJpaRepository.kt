package com.aicrafthub.lab.adapter.outbound.persistence.experiment

import org.springframework.data.jpa.repository.JpaRepository
import java.util.UUID

interface ExperimentJpaRepository : JpaRepository<ExperimentJpaEntity, Long> {
    fun findByPublicId(publicId: UUID): ExperimentJpaEntity?
}

interface ExperimentVariantJpaRepository : JpaRepository<ExperimentVariantJpaEntity, Long> {
    fun findByExperimentId(experimentId: Long): List<ExperimentVariantJpaEntity>

    fun findByExperimentIdIn(experimentIds: List<Long>): List<ExperimentVariantJpaEntity>

    fun existsByPublicId(publicId: UUID): Boolean
}

interface ExperimentImpressionJpaRepository : JpaRepository<ExperimentImpressionJpaEntity, Long>
