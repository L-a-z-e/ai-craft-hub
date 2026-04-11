package com.aicrafthub.craft.application.port.outbound.skill

import java.util.UUID

/**
 * AI 품질 분석 Output Port.
 * ai-service를 통해 스킬 품질을 분석한다.
 */
interface AIAnalyzerPort {
    fun analyzeQuality(request: AnalyzeQualityRequest): AnalyzeQualityResult
}

/** 품질 분석 요청 */
data class AnalyzeQualityRequest(
    val skillId: UUID,
    val title: String,
    val description: String,
    val components: List<SkillComponentData>,
    val tags: List<String>,
)

/** 컴포넌트 데이터 (도메인 의존 없는 DTO) */
data class SkillComponentData(
    val type: String,
    val content: String,
)

/** 품질 분석 결과 */
data class AnalyzeQualityResult(
    val score: Double,
    val breakdown: Map<String, Double>,
    val suggestions: List<String>,
    val reasoning: String = "",
)
