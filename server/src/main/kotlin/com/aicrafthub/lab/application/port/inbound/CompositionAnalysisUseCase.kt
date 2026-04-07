package com.aicrafthub.lab.application.port.inbound

import com.aicrafthub.lab.application.port.outbound.CompositionAnalysisResult
import java.util.UUID

/** 스킬 조합 분석 Input Port */
interface CompositionAnalysisUseCase {
    fun analyzeComposition(
        skillIds: List<UUID>,
        userId: UUID,
    ): CompositionAnalysisResult
}
