package com.aicrafthub.lab.application.port.inbound.watermark

import com.aicrafthub.lab.application.dto.watermark.WatermarkVerifyResult
import com.aicrafthub.lab.application.dto.watermark.WatermarkedContentResult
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
