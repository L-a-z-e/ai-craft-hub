package com.aicrafthub.craft.adapter.outbound.ai

import com.aicrafthub.craft.adapter.config.AIServiceProperties
import com.aicrafthub.craft.application.port.outbound.skill.AIAnalyzerPort
import com.aicrafthub.craft.application.port.outbound.skill.AnalyzeQualityRequest
import com.aicrafthub.craft.application.port.outbound.skill.AnalyzeQualityResult
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
import org.slf4j.LoggerFactory
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import java.time.Duration

/**
 * ai-service 품질 분석 어댑터.
 * WebClient + Resilience4j Circuit Breaker로 장애 격리.
 */
@Component
class AIAnalyzerAdapter(
    private val aiServiceWebClient: WebClient,
    private val aiServiceProperties: AIServiceProperties,
) : AIAnalyzerPort {
    private val log = LoggerFactory.getLogger(javaClass)

    @CircuitBreaker(name = "aiService", fallbackMethod = "fallbackAnalyze")
    override fun analyzeQuality(request: AnalyzeQualityRequest): AnalyzeQualityResult {
        val requestBody =
            mapOf(
                "skill_id" to request.skillId.toString(),
                "title" to request.title,
                "description" to request.description,
                "components" to request.components.map { mapOf("type" to it.type, "content" to it.content) },
                "tags" to request.tags,
            )

        val response =
            aiServiceWebClient
                .post()
                .uri("/api/v1/ai/analyze")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(AiAnalyzeApiResponse::class.java)
                .timeout(Duration.ofSeconds(aiServiceProperties.timeoutSeconds))
                .block()

        val data =
            response?.data
                ?: return fallbackResult()

        return AnalyzeQualityResult(
            score = data.score,
            breakdown = data.breakdown,
            suggestions = data.suggestions,
            reasoning = data.reasoning ?: "",
        )
    }

    @Suppress("unused")
    private fun fallbackAnalyze(
        request: AnalyzeQualityRequest,
        t: Throwable,
    ): AnalyzeQualityResult {
        log.warn("ai-service 품질 분석 실패, fallback 점수 반환: {}", t.message)
        return fallbackResult()
    }

    private fun fallbackResult(): AnalyzeQualityResult =
        AnalyzeQualityResult(
            score = 0.5,
            breakdown =
                mapOf(
                    "structure" to 0.5,
                    "clarity" to 0.5,
                    "completeness" to 0.5,
                    "reusability" to 0.0,
                    "best_practices" to 0.0,
                ),
            suggestions = emptyList(),
            reasoning = "",
        )
}

/** ai-service 응답 매핑용 내부 DTO */
private data class AiAnalyzeApiResponse(
    val success: Boolean,
    val data: AiAnalyzeData?,
)

private data class AiAnalyzeData(
    val score: Double,
    val breakdown: Map<String, Double>,
    val suggestions: List<String>,
    val reasoning: String? = null,
)
