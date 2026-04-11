package com.aicrafthub.lab.application.port.outbound.experiment

import com.aicrafthub.lab.domain.model.experiment.Experiment
import com.aicrafthub.lab.domain.model.experiment.ExperimentId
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
