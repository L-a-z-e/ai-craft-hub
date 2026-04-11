package com.aicrafthub.lab.application.port.inbound.composition

import com.aicrafthub.lab.application.port.outbound.composition.CompositionAnalysisResult
import java.util.UUID

/** 스킬 조합 분석 Input Port */
interface CompositionAnalysisUseCase {
    fun analyzeComposition(
        skillIds: List<UUID>,
        userId: UUID,
    ): CompositionAnalysisResult
}
