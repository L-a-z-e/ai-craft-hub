package com.aicrafthub.craft.adapter.inbound.web.version

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank

@Schema(description = "스킬 버전 생성 요청")
data class CreateVersionRequest(
    @field:Schema(description = "변경 로그")
    val changelog: String? = null,
    @field:Schema(description = "버전 증가 유형 (MAJOR, MINOR, PATCH)", example = "PATCH")
    @field:NotBlank
    val bumpType: String,
)
