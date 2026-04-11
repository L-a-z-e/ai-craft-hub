package com.aicrafthub.lab.application.dto.watermark

import io.swagger.v3.oas.annotations.media.Schema
import java.time.Instant
import java.util.UUID

@Schema(description = "워터마크 적용 결과")
data class WatermarkedContentResult(
    val purchaseId: UUID,
    val watermarkedContent: String,
    val watermarkHash: String,
)

@Schema(description = "워터마크 검증 결과")
data class WatermarkVerifyResult(
    val found: Boolean,
    val buyerId: UUID?,
    val buyerNickname: String?,
    val skillId: UUID?,
    val purchasedAt: Instant?,
    val confidence: Double,
)
