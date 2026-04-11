package com.aicrafthub.review.application.dto.report

import java.util.UUID

data class CreateReportCommand(
    val reporterId: UUID,
    val skillId: UUID,
    val reason: String,
    val description: String?,
)
