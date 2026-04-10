package com.aicrafthub.review.adapter.inbound.web.dto.report

import io.swagger.v3.oas.annotations.media.Schema
import java.util.UUID

@Schema(description = "스킬 신고 요청")
data class CreateReportRequest(
    @Schema(description = "신고 대상 스킬 ID")
    val skillId: UUID,
    @Schema(description = "신고 사유: SPAM, INAPPROPRIATE, COPYRIGHT, MISLEADING, OTHER", example = "SPAM")
    val reason: String,
    @Schema(description = "상세 설명", example = "스팸 콘텐츠입니다")
    val description: String? = null,
)
