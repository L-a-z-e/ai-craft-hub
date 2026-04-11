package com.aicrafthub.community.adapter.inbound.web.discussion.dto

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size

@Schema(description = "질문 작성 요청")
data class CreateDiscussionRequest(
    @field:NotBlank
    @field:Size(max = 200)
    @Schema(description = "질문 제목", example = "이 스킬에서 context를 어떻게 설정하나요?")
    val title: String,
    @field:NotBlank
    @field:Size(max = 5000)
    @Schema(description = "질문 내용", example = "코드 리뷰에 이 스킬을 사용하려고 하는데...")
    val content: String,
)

@Schema(description = "답변 작성 요청")
data class CreateReplyRequest(
    @field:NotBlank
    @field:Size(max = 5000)
    @Schema(description = "답변 내용", example = "context 섹션에서 프로젝트 구조를 지정하면 됩니다.")
    val content: String,
)

@Schema(description = "디스커션 수정 요청")
data class UpdateDiscussionRequest(
    @field:NotBlank
    @field:Size(max = 5000)
    @Schema(description = "수정된 내용")
    val content: String,
)
