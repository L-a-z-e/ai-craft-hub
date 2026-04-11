package com.aicrafthub.lab.application.service.composition

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.lab.application.port.inbound.composition.CompositionAnalysisUseCase
import com.aicrafthub.lab.application.port.outbound.LabSkillInfoPort
import com.aicrafthub.lab.application.port.outbound.composition.AICompositionPort
import com.aicrafthub.lab.application.port.outbound.composition.CompositionAnalysisRequest
import com.aicrafthub.lab.application.port.outbound.composition.CompositionAnalysisResult
import com.aicrafthub.lab.application.port.outbound.composition.CompositionSkillInput
import com.aicrafthub.lab.domain.model.shared.LabErrorCode
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional
import java.util.UUID

@Service
@Transactional(readOnly = true)
class CompositionAnalysisService(
    private val aiCompositionPort: AICompositionPort,
    private val skillInfoPort: LabSkillInfoPort,
) : CompositionAnalysisUseCase {
    override fun analyzeComposition(
        skillIds: List<UUID>,
        userId: UUID,
    ): CompositionAnalysisResult {
        val summaries = skillInfoPort.getSkillSummaries(skillIds)
        if (summaries.size < 2) {
            throw BusinessException(LabErrorCode.COMPOSITION_ANALYSIS_FAILED)
        }

        val request =
            CompositionAnalysisRequest(
                skills =
                    summaries.map {
                        CompositionSkillInput(
                            skillId = it.id.toString(),
                            title = it.title,
                            description = it.description,
                            tags = it.tags,
                            content = it.content,
                        )
                    },
            )

        return aiCompositionPort.analyzeComposition(request)
    }
}
