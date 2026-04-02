package com.aicrafthub.craft.adapter.inbound.web.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank

@Schema(description = "스킬 컴포넌트 생성 요청")
data class CreateComponentRequest(
    @field:Schema(description = "컴포넌트 유형 (PROMPT, CONTEXT, TOOL, OUTPUT)", example = "PROMPT")
    @field:NotBlank
    val type: String,
    @field:Schema(description = "컴포넌트 내용")
    @field:NotBlank
    val content: String,
    @field:Schema(description = "정렬 순서", example = "0")
    val orderIndex: Int = 0,
)

@Schema(description = "스킬 컴포넌트 수정 요청")
data class UpdateComponentRequest(
    @field:Schema(description = "컴포넌트 내용")
    val content: String? = null,
    @field:Schema(description = "정렬 순서")
    val orderIndex: Int? = null,
)
