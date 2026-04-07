package com.aicrafthub.lab.application.port.outbound

import com.aicrafthub.lab.domain.model.Experiment
import com.aicrafthub.lab.domain.model.ExperimentId
import java.util.UUID

/** Experiment 저장소 Output Port */
interface ExperimentRepository {
    fun save(experiment: Experiment): Experiment

    fun findById(id: ExperimentId): Experiment?

    fun findByCreatorId(
        creatorId: UUID,
        page: Int,
        size: Int,
    ): List<Experiment>

    fun countByCreatorId(creatorId: UUID): Long
}
