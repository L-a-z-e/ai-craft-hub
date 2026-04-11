package com.aicrafthub.lab.application.dto.harness

import com.aicrafthub.lab.domain.model.harness.Harness
import com.aicrafthub.lab.domain.model.harness.HarnessSkillBinding
import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant
import java.util.UUID

@Schema(description = "Harness 요약")
data class HarnessResult(
    val id: UUID,
    val creatorId: UUID,
    val creatorNickname: String?,
    val name: String,
    val description: String?,
    val isPublic: Boolean,
    val status: String,
    val skillCount: Int,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        fun from(
            harness: Harness,
            creatorNickname: String? = null,
        ): HarnessResult =
            HarnessResult(
                id = harness.id.value,
                creatorId = harness.creatorId,
                creatorNickname = creatorNickname,
                name = harness.name,
                description = harness.description,
                isPublic = harness.isPublic,
                status = harness.status.name,
                skillCount = harness.skills.size,
                createdAt = harness.createdAt,
                updatedAt = harness.updatedAt,
            )
    }
}

@Schema(description = "Harness 상세 (스킬 바인딩 포함)")
data class HarnessDetailResult(
    val id: UUID,
    val creatorId: UUID,
    val creatorNickname: String?,
    val name: String,
    val description: String?,
    val isPublic: Boolean,
    val status: String,
    val skills: List<HarnessSkillResult>,
    val createdAt: Instant,
    val updatedAt: Instant,
) {
    companion object {
        fun from(
            harness: Harness,
            creatorNickname: String? = null,
            skillTitles: Map<UUID, String?> = emptyMap(),
        ): HarnessDetailResult =
            HarnessDetailResult(
                id = harness.id.value,
                creatorId = harness.creatorId,
                creatorNickname = creatorNickname,
                name = harness.name,
                description = harness.description,
                isPublic = harness.isPublic,
                status = harness.status.name,
                skills = harness.skills.map { HarnessSkillResult.from(it, skillTitles[it.skillId]) },
                createdAt = harness.createdAt,
                updatedAt = harness.updatedAt,
            )
    }
}

@Schema(description = "Harness 스킬 바인딩")
data class HarnessSkillResult(
    val skillId: UUID,
    val skillTitle: String?,
    val orderIndex: Int,
    val configuration: Map<String, Any>,
) {
    companion object {
        fun from(
            binding: HarnessSkillBinding,
            skillTitle: String? = null,
        ): HarnessSkillResult =
            HarnessSkillResult(
                skillId = binding.skillId,
                skillTitle = skillTitle,
                orderIndex = binding.orderIndex,
                configuration = binding.configuration,
            )
    }
}
