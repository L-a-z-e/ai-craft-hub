package com.aicrafthub.review.adapter.inbound.web.dto.report

import io.swagger.v3.oas.annotations.media.Schema
import jakarta.validation.constraints.NotBlank
import jakarta.validation.constraints.Size
import java.util.UUID

@Schema(description = "스킬 신고 요청")
data class CreateReportRequest(
    @field:Schema(description = "신고 대상 스킬 ID")
    val skillId: UUID,
    @field:Schema(description = "신고 사유: SPAM, INAPPROPRIATE, COPYRIGHT, MISLEADING, OTHER", example = "SPAM")
    @field:NotBlank
    @field:Size(max = 50)
    val reason: String,
    @field:Schema(description = "상세 설명 (최대 1000자)", example = "스팸 콘텐츠입니다")
    @field:Size(max = 1000)
    val description: String? = null,
)
