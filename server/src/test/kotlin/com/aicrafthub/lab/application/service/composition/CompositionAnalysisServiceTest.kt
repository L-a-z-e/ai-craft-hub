package com.aicrafthub.lab.application.service.composition

import com.aicrafthub.common.domain.model.BusinessException
import com.aicrafthub.lab.application.port.outbound.LabSkillInfoPort
import com.aicrafthub.lab.application.port.outbound.LabSkillSummary
import com.aicrafthub.lab.application.port.outbound.composition.AICompositionPort
import com.aicrafthub.lab.application.port.outbound.composition.CompositionAnalysisResult
import com.aicrafthub.lab.domain.model.shared.LabErrorCode
import io.mockk.every
import io.mockk.mockk
import io.mockk.verify
import org.junit.jupiter.api.Assertions.assertEquals
import org.junit.jupiter.api.BeforeEach
import org.junit.jupiter.api.DisplayName
import org.junit.jupiter.api.Nested
import org.junit.jupiter.api.Test
import org.junit.jupiter.api.assertThrows
import java.util.UUID

@DisplayName("CompositionAnalysisService — AI 구성분석")
class CompositionAnalysisServiceTest {
    private val aiCompositionPort = mockk<AICompositionPort>()
    private val skillInfoPort = mockk<LabSkillInfoPort>()
    private lateinit var service: CompositionAnalysisService

    private val userId: UUID = UUID.randomUUID()
    private val skillAId: UUID = UUID.randomUUID()
    private val skillBId: UUID = UUID.randomUUID()

    private val mockResult =
        CompositionAnalysisResult(
            synergyScore = 0.85,
            compatibility = emptyList(),
            suggestedOrdering = listOf(skillAId.toString(), skillBId.toString()),
            usageTips = listOf("함께 사용하면 효과적입니다."),
        )

    @BeforeEach
    fun setUp() {
        service =
            CompositionAnalysisService(
                aiCompositionPort = aiCompositionPort,
                skillInfoPort = skillInfoPort,
            )
    }

    @Nested
    @DisplayName("analyzeComposition()")
    inner class AnalyzeComposition {
        @Test
        fun `should_returnAnalysisResult_when_twoOrMorePublishedSkillsProvided`() {
            every { skillInfoPort.getSkillSummaries(listOf(skillAId, skillBId)) } returns
                listOf(
                    LabSkillSummary(skillAId, "스킬 A", "설명A", listOf("tagA"), "콘텐츠A"),
                    LabSkillSummary(skillBId, "스킬 B", "설명B", listOf("tagB"), null),
                )
            every { aiCompositionPort.analyzeComposition(any()) } returns mockResult

            val result = service.analyzeComposition(listOf(skillAId, skillBId), userId)

            assertEquals(0.85, result.synergyScore)
            verify(exactly = 1) { aiCompositionPort.analyzeComposition(any()) }
        }

        @Test
        fun `should_throwCompositionAnalysisFailed_when_fewerThanTwoSkillsResolved`() {
            // skillInfoPort가 1개 미만의 스킬 요약을 반환하는 경우 (존재하지 않거나 비공개)
            every { skillInfoPort.getSkillSummaries(any()) } returns
                listOf(
                    LabSkillSummary(skillAId, "스킬 A", "설명A", emptyList(), null),
                )

            val ex =
                assertThrows<BusinessException> {
                    service.analyzeComposition(listOf(skillAId, UUID.randomUUID()), userId)
                }
            assertEquals(LabErrorCode.COMPOSITION_ANALYSIS_FAILED, ex.errorCode)
            verify(exactly = 0) { aiCompositionPort.analyzeComposition(any()) }
        }

        @Test
        fun `should_passSkillContentToAIPort_when_contentIsPresent`() {
            val content = "상세 프롬프트 내용"
            every { skillInfoPort.getSkillSummaries(listOf(skillAId, skillBId)) } returns
                listOf(
                    LabSkillSummary(skillAId, "스킬 A", "설명A", listOf("tag"), content),
                    LabSkillSummary(skillBId, "스킬 B", "설명B", emptyList(), null),
                )
            every { aiCompositionPort.analyzeComposition(any()) } returns mockResult

            service.analyzeComposition(listOf(skillAId, skillBId), userId)

            verify {
                aiCompositionPort.analyzeComposition(
                    match { req ->
                        req.skills.any { it.content == content }
                    },
                )
            }
        }
    }
}
