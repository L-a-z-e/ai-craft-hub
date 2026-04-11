package com.aicrafthub.lab.adapter.outbound.external.composition

import com.aicrafthub.lab.application.port.outbound.composition.AICompositionPort
import com.aicrafthub.lab.application.port.outbound.composition.CompatibilityPair
import com.aicrafthub.lab.application.port.outbound.composition.CompositionAnalysisRequest
import com.aicrafthub.lab.application.port.outbound.composition.CompositionAnalysisResult
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
import org.slf4j.LoggerFactory
import org.springframework.beans.factory.annotation.Value
import org.springframework.stereotype.Component
import org.springframework.web.reactive.function.client.WebClient
import java.time.Duration

/** ai-service 스킬 조합 분석 어댑터 */
@Component
class AICompositionAdapter(
    private val aiServiceWebClient: WebClient,
    @Value("\${app.ai-service.timeout-seconds:10}")
    private val timeoutSeconds: Long,
) : AICompositionPort {
    private val log = LoggerFactory.getLogger(javaClass)

    @CircuitBreaker(name = "aiService", fallbackMethod = "fallbackAnalyze")
    override fun analyzeComposition(request: CompositionAnalysisRequest): CompositionAnalysisResult {
        val requestBody =
            mapOf(
                "skills" to
                    request.skills.map { skill ->
                        mapOf(
                            "skill_id" to skill.skillId,
                            "title" to skill.title,
                            "description" to skill.description,
                            "tags" to skill.tags,
                            "content" to skill.content,
                        )
                    },
            )

        val response =
            aiServiceWebClient
                .post()
                .uri("/api/v1/ai/compose")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(CompositionApiResponse::class.java)
                .timeout(Duration.ofSeconds(timeoutSeconds))
                .block()

        val data = response?.data ?: return fallbackResult()

        return CompositionAnalysisResult(
            synergyScore = data.synergyScore,
            compatibility =
                data.compatibility.map {
                    CompatibilityPair(
                        skillA = it.skillA,
                        skillB = it.skillB,
                        score = it.score,
                        reason = it.reason,
                    )
                },
            suggestedOrdering = data.suggestedOrdering,
            usageTips = data.usageTips,
        )
    }

    @Suppress("unused")
    private fun fallbackAnalyze(
        request: CompositionAnalysisRequest,
        t: Throwable,
    ): CompositionAnalysisResult {
        log.warn("ai-service 조합 분석 실패, fallback 반환: {}", t.message)
        return fallbackResult()
    }

    private fun fallbackResult(): CompositionAnalysisResult =
        CompositionAnalysisResult(
            synergyScore = 0.5,
            compatibility = emptyList(),
            suggestedOrdering = emptyList(),
            usageTips = listOf("AI 분석 서비스가 일시적으로 불가합니다. 나중에 다시 시도해주세요."),
        )
}

private data class CompositionApiResponse(
    val success: Boolean,
    val data: CompositionData?,
)

private data class CompositionData(
    val synergyScore: Double,
    val compatibility: List<CompatibilityData>,
    val suggestedOrdering: List<String>,
    val usageTips: List<String>,
)

private data class CompatibilityData(
    val skillA: String,
    val skillB: String,
    val score: Double,
    val reason: String,
)
