package com.aicrafthub.craft.adapter.inbound.web.component

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.NotEmpty
import jakarta.validation.constraints.Size
import java.util.UUID

@Schema(description = "스킬 컴포넌트 생성 요청")
data class CreateComponentRequest(
    @field:Schema(description = "컴포넌트 유형 (PROMPT, CONTEXT, TOOL, OUTPUT)", example = "PROMPT")
    @field:NotBlank
    @field:Size(max = 50)
    val type: String,
    @field:Schema(description = "컴포넌트 내용 (최대 5000자)")
    @field:NotBlank
    @field:Size(max = 5000)
    val content: String,
    @field:Schema(description = "정렬 순서", example = "0")
    val orderIndex: Int = 0,
)

@Schema(description = "스킬 컴포넌트 수정 요청")
data class UpdateComponentRequest(
    @field:Schema(description = "컴포넌트 내용 (최대 5000자)")
    @field:Size(max = 5000)
    val content: String? = null,
    @field:Schema(description = "정렬 순서")
    val orderIndex: Int? = null,
)

@Schema(description = "컴포넌트 순서 변경 요청")
data class ReorderComponentsRequest(
    @field:Schema(description = "새 순서대로 정렬된 컴포넌트 ID 목록", example = "[\"uuid1\", \"uuid2\"]")
    @field:NotEmpty
    @field:Size(max = 100)
    val componentIds: List<UUID>,
)
