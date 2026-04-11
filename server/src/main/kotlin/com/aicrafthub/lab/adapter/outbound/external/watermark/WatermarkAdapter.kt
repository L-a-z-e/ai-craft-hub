package com.aicrafthub.lab.adapter.outbound.external.watermark

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.lab.application.port.outbound.watermark.WatermarkExtractRequest
import com.aicrafthub.lab.application.port.outbound.watermark.WatermarkExtractResult
import com.aicrafthub.lab.application.port.outbound.watermark.WatermarkInsertRequest
import com.aicrafthub.lab.application.port.outbound.watermark.WatermarkInsertResult
import com.aicrafthub.lab.application.port.outbound.watermark.WatermarkPort
import com.aicrafthub.lab.domain.model.shared.LabErrorCode
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import java.time.Duration

/** ai-service 워터마크 어댑터 */
@Component
class WatermarkAdapter(
    private val aiServiceWebClient: WebClient,
    @Value("\${app.ai-service.timeout-seconds:10}")
    private val timeoutSeconds: Long,
) : WatermarkPort {
    private val log = LoggerFactory.getLogger(javaClass)

    @CircuitBreaker(name = "aiService", fallbackMethod = "fallbackInsert")
    override fun insertWatermark(request: WatermarkInsertRequest): WatermarkInsertResult {
        val requestBody =
            mapOf(
                "content" to request.content,
                "buyer_id" to request.buyerId,
            )

        val response =
            aiServiceWebClient
                .post()
                .uri("/api/v1/ai/watermark/insert")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(WatermarkInsertApiResponse::class.java)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .block()

        val data = response?.data ?: throw BusinessException(LabErrorCode.WATERMARK_FAILED)

        return WatermarkInsertResult(
            watermarkedContent = data.watermarkedContent,
            watermarkHash = data.watermarkHash,
        )
    }

    @CircuitBreaker(name = "aiService", fallbackMethod = "fallbackExtract")
    override fun extractWatermark(request: WatermarkExtractRequest): WatermarkExtractResult {
        val requestBody = mapOf("content" to request.content)

        val response =
            aiServiceWebClient
                .post()
                .uri("/api/v1/ai/watermark/extract")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(WatermarkExtractApiResponse::class.java)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .block()

        val data = response?.data ?: return WatermarkExtractResult(false, null, null, 0.0)

        return WatermarkExtractResult(
            found = data.found,
            buyerId = data.buyerId,
            watermarkHash = data.watermarkHash,
            confidence = data.confidence,
        )
    }

    @Suppress("unused")
    private fun fallbackInsert(
        request: WatermarkInsertRequest,
        t: Throwable,
    ): WatermarkInsertResult {
        log.error("워터마크 삽입 실패: {}", t.message)
        throw BusinessException(LabErrorCode.WATERMARK_FAILED)
    }

    @Suppress("unused")
    private fun fallbackExtract(
        request: WatermarkExtractRequest,
        t: Throwable,
    ): WatermarkExtractResult {
        log.warn("워터마크 추출 실패, fallback 반환: {}", t.message)
        return WatermarkExtractResult(found = false, buyerId = null, watermarkHash = null, confidence = 0.0)
    }
}

private data class WatermarkInsertApiResponse(
    val success: Boolean,
    val data: WatermarkInsertData?,
)

private data class WatermarkInsertData(
    val watermarkedContent: String,
    val watermarkHash: String,
)

private data class WatermarkExtractApiResponse(
    val success: Boolean,
    val data: WatermarkExtractData?,
)

private data class WatermarkExtractData(
    val found: Boolean,
    val buyerId: String?,
    val watermarkHash: String?,
    val confidence: Double,
)
