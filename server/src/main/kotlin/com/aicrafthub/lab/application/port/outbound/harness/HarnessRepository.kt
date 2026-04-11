package com.aicrafthub.lab.application.port.outbound.harness

import com.aicrafthub.lab.domain.model.harness.Harness
import com.aicrafthub.lab.domain.model.harness.HarnessId
import java.util.UUID

/** Harness 저장소 Output Port */
interface HarnessRepository {
    fun save(harness: Harness): Harness

    fun findById(id: HarnessId): Harness?

    fun findByCreatorId(
        creatorId: UUID,
        page: Int,
        size: Int,
    ): List<Harness>

    fun countByCreatorId(creatorId: UUID): Long

    fun findPublished(
        page: Int,
        size: Int,
    ): List<Harness>

    fun countPublished(): Long

    fun delete(id: HarnessId)
}
