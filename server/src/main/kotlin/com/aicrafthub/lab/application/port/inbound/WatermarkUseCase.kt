package com.aicrafthub.lab.application.port.inbound

import com.aicrafthub.lab.application.dto.WatermarkVerifyResult
import com.aicrafthub.lab.application.dto.WatermarkedContentResult
import java.util.UUID

/** 워터마크 Input Port */
interface WatermarkUseCase {
    fun applyWatermark(
        purchaseId: UUID,
        content: String,
        buyerId: UUID,
    ): WatermarkedContentResult

    fun verifyWatermark(content: String): WatermarkVerifyResult
}
