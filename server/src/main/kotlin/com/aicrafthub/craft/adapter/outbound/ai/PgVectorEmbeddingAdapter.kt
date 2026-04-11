package com.aicrafthub.craft.adapter.outbound.ai

import com.aicrafthub.craft.adapter.config.AIServiceProperties
import com.aicrafthub.craft.application.port.outbound.skill.EmbeddingPort
import com.pgvector.PGvector
import io.github.resilience4j.circuitbreaker.annotation.CircuitBreaker
import org.slf4j.LoggerFactory
import org.springframework.jdbc.core.JdbcTemplate
import org.springframework.stereotype.Repository
import org.springframework.web.reactive.function.client.WebClient
import java.time.Duration
import java.util.UUID

/**
 * PGVector 임베딩 저장 + ai-service 임베딩 생성 어댑터.
 */
@Repository
class PgVectorEmbeddingAdapter(
    private val aiServiceWebClient: WebClient,
    private val jdbcTemplate: JdbcTemplate,
    private val aiServiceProperties: AIServiceProperties,
) : EmbeddingPort {
    private val log = LoggerFactory.getLogger(javaClass)

    @CircuitBreaker(name = "aiService", fallbackMethod = "fallbackEmbedding")
    override fun generateEmbedding(text: String): FloatArray {
        val requestBody = mapOf("text" to text)

        val response =
            aiServiceWebClient
                .post()
                .uri("/api/v1/ai/embed")
                .bodyValue(requestBody)
                .retrieve()
                .bodyToMono(AiEmbedApiResponse::class.java)
                .timeout(Duration.ofSeconds(aiServiceProperties.timeoutSeconds))
                .block()

        val embedding =
            response?.data?.embedding
                ?: throw IllegalStateException("ai-service 임베딩 생성 실패")

        return embedding.map { it.toFloat() }.toFloatArray()
    }

    @Suppress("unused")
    private fun fallbackEmbedding(
        text: String,
        t: Throwable,
    ): FloatArray {
        log.warn("ai-service 임베딩 생성 실패, 빈 배열 반환: {}", t.message)
        return FloatArray(0)
    }

    override fun storeEmbedding(
        skillId: UUID,
        embedding: FloatArray,
    ) {
        val pgVector = PGvector(embedding)
        jdbcTemplate.update(
            "UPDATE skills SET embedding = ? WHERE id = ?",
            pgVector,
            skillId,
        )
        log.info("action=store_embedding, skillId={}, dimensions={}", skillId, embedding.size)
    }
}

/** ai-service 임베딩 응답 매핑용 내부 DTO */
private data class AiEmbedApiResponse(
    val success: Boolean,
    val data: AiEmbedData?,
)

private data class AiEmbedData(
    val embedding: List<Double>,
    val dimensions: Int,
)
