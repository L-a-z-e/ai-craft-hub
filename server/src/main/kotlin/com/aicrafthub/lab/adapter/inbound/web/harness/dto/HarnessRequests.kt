package com.aicrafthub.lab.adapter.inbound.web.harness.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.util.UUID

@Schema(description = "Harness 생성 요청")
data class CreateHarnessRequest(
    @field:NotBlank
    @field:Size(max = 100)
    @Schema(description = "Harness 이름", example = "AI 글쓰기 워크플로우")
    val name: String,
    @field:Size(max = 2000)
    @Schema(description = "설명")
    val description: String? = null,
)

@Schema(description = "Harness 수정 요청")
data class UpdateHarnessRequest(
    @field:NotBlank
    @field:Size(max = 100)
    @Schema(description = "Harness 이름")
    val name: String,
    @field:Size(max = 2000)
    @Schema(description = "설명")
    val description: String? = null,
)

@Schema(description = "Harness에 스킬 추가 요청")
data class AddSkillRequest(
    @Schema(description = "스킬 ID")
    val skillId: UUID,
    @Schema(description = "순서", example = "0")
    val orderIndex: Int = 0,
    @Schema(description = "스킬별 설정")
    val configuration: Map<String, Any> = emptyMap(),
)
