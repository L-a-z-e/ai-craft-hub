package com.aicrafthub.lab.application.port.inbound.harness

import com.aicrafthub.lab.application.dto.harness.HarnessDetailResult
import com.aicrafthub.lab.application.dto.harness.HarnessResult
import java.util.UUID

/** Harness Input Port */
interface HarnessUseCase {
    fun create(
        name: String,
        description: String?,
        userId: UUID,
    ): HarnessResult

    fun update(
        harnessId: UUID,
        name: String,
        description: String?,
        userId: UUID,
    ): HarnessResult

    fun addSkill(
        harnessId: UUID,
        skillId: UUID,
        orderIndex: Int,
        configuration: Map<String, Any>,
        userId: UUID,
    ): HarnessDetailResult

    fun removeSkill(
        harnessId: UUID,
        skillId: UUID,
        userId: UUID,
    ): HarnessDetailResult

    fun publish(
        harnessId: UUID,
        userId: UUID,
    ): HarnessResult

    fun archive(
        harnessId: UUID,
        userId: UUID,
    )

    fun delete(
        harnessId: UUID,
        userId: UUID,
    )

    fun getById(
        harnessId: UUID,
        currentUserId: UUID?,
    ): HarnessDetailResult

    fun getMyHarnesses(
        userId: UUID,
        page: Int,
        size: Int,
    ): HarnessListResult

    fun getPublicHarnesses(
        page: Int,
        size: Int,
    ): HarnessListResult
}

data class HarnessListResult(
    val items: List<HarnessResult>,
    val totalElements: Long,
    val totalPages: Int,
)
