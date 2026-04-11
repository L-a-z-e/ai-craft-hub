package com.aicrafthub.lab.application.port.outbound.watermark

/** 디지털 워터마크 External Port */
interface WatermarkPort {
    fun insertWatermark(request: WatermarkInsertRequest): WatermarkInsertResult

    fun extractWatermark(request: WatermarkExtractRequest): WatermarkExtractResult
}

data class WatermarkInsertRequest(
    val content: String,
    val buyerId: String,
)

data class WatermarkInsertResult(
    val watermarkedContent: String,
    val watermarkHash: String,
)

data class WatermarkExtractRequest(
    val content: String,
)

data class WatermarkExtractResult(
    val found: Boolean,
    val buyerId: String?,
    val watermarkHash: String?,
    val confidence: Double,
)
