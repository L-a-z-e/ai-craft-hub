package com.aicrafthub.craft.adapter.inbound.web.skill

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

@Schema(description = "SKILL.md 임포트 요청")
data class ImportSkillMdRequest(
    @field:Schema(description = "SKILL.md 원본 텍스트 (최대 50000자)")
    @field:NotBlank
    @field:Size(max = 50000)
    val content: String,
)
