package com.aicrafthub.craft.domain.model

/**
 * 스킬 품질 점수. AI 품질 분석 결과를 나타낸다.
 * Step 3에서는 기본 검증만 수행하고, Step 4b에서 ai-service가 상세 분석한다.
 */
data class QualityScore(
    val score: Double,
    val breakdown: Map<String, Double>,
) {
    init {
        require(score in 0.0..1.0) { "점수는 0.0~1.0 범위여야 합니다: $score" }
        breakdown.values.forEach { value ->
            require(value in 0.0..1.0) { "세부 점수는 0.0~1.0 범위여야 합니다: $value" }
        }
    }

    companion object {
        fun of(
            completeness: Double,
            structure: Double,
            clarity: Double,
        ): QualityScore {
            val breakdown =
                mapOf(
                    "completeness" to completeness,
                    "structure" to structure,
                    "clarity" to clarity,
                )
            val score = breakdown.values.average()
            return QualityScore(score = score, breakdown = breakdown)
        }
    }
}
