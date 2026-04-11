package com.aicrafthub.review.application.port.inbound.usage

import java.util.UUID

/** 사용 이력 기록 Input Port */
interface RecordUsageUseCase {
    fun record(
        skillId: UUID,
        userId: UUID?,
        action: String,
    )
}
