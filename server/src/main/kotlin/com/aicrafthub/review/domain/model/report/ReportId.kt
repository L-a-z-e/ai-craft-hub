package com.aicrafthub.review.domain.model.report

import java.util.UUID

@JvmInline
value class ReportId(
    val value: UUID,
) {
    companion object {
        fun generate(): ReportId = ReportId(UUID.randomUUID())
    }

    override fun toString(): String = value.toString()
}
