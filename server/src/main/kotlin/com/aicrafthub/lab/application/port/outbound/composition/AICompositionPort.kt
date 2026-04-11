package com.aicrafthub.lab.application.port.outbound.composition

/** AI 스킬 조합 분석 External Port */
interface AICompositionPort {
    fun analyzeComposition(request: CompositionAnalysisRequest): CompositionAnalysisResult
}

data class CompositionAnalysisRequest(
    val skills: List<CompositionSkillInput>,
)

data class CompositionSkillInput(
    val skillId: String,
    val title: String,
    val description: String,
    val tags: List<String>,
    val content: String?,
)

data class CompositionAnalysisResult(
    val synergyScore: Double,
    val compatibility: List<CompatibilityPair>,
    val suggestedOrdering: List<String>,
    val usageTips: List<String>,
)

data class CompatibilityPair(
    val skillA: String,
    val skillB: String,
    val score: Double,
    val reason: String,
)
