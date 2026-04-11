package com.aicrafthub.lab.adapter.inbound.web.experiment.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.Max
import jakarta.validation.constraints.Min
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.util.UUID

@Schema(description = "실험 생성 요청")
data class CreateExperimentRequest(
    @field:NotBlank
    @field:Size(max = 200)
    @Schema(description = "실험 이름", example = "프롬프트 A vs B 테스트")
    val name: String,
    @field:Size(max = 2000)
    @Schema(description = "설명")
    val description: String? = null,
    @Schema(description = "변형 A 스킬 ID")
    val variantASkillId: UUID,
    @Schema(description = "변형 B 스킬 ID")
    val variantBSkillId: UUID,
    @field:Min(1)
    @field:Max(99)
    @Schema(description = "변형 A 트래픽 비율 (%)", example = "50")
    val trafficPercentageA: Int = 50,
)

@Schema(description = "실험 완료 요청")
data class CompleteExperimentRequest(
    @Schema(description = "우승 변형 ID")
    val winnerVariantId: UUID,
)
