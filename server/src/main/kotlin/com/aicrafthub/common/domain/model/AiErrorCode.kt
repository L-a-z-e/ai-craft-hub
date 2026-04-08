package com.aicrafthub.common.domain.model

enum class AiErrorCode(
    override val code: String,
    override val httpStatus: Int,
    override val message: String,
) : ErrorCode {
    AI_SERVICE_UNAVAILABLE("AI-0001", 503, "AI service is temporarily unavailable"),
    AI_ANALYSIS_FAILED("AI-0002", 500, "AI quality analysis failed"),
    AI_EMBEDDING_FAILED("AI-0003", 500, "Embedding generation failed"),
}
