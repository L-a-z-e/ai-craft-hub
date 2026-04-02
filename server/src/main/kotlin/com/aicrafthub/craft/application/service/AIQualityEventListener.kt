package com.aicrafthub.craft.application.service

import com.aicrafthub.craft.application.port.outbound.AIAnalyzerPort
import com.aicrafthub.craft.application.port.outbound.AnalyzeQualityRequest
import com.aicrafthub.craft.application.port.outbound.EmbeddingPort
import com.aicrafthub.craft.application.port.outbound.SkillComponentData
import com.aicrafthub.craft.application.port.outbound.SkillRepository
import com.aicrafthub.craft.domain.event.SkillPublishedEvent
import com.aicrafthub.craft.domain.model.QualityScore
import com.aicrafthub.craft.domain.model.SkillId
import org.slf4j.LoggerFactory
import org.springframework.context.event.EventListener
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Component

/**
 * 스킬 게시 이벤트 리스너.
 * 비동기로 AI 품질 분석 + 임베딩 생성을 수행한다.
 */
@Component
class AIQualityEventListener(
    private val aiAnalyzerPort: AIAnalyzerPort,
    private val embeddingPort: EmbeddingPort,
    private val skillRepository: SkillRepository,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Async("aiTaskExecutor")
    @EventListener
    fun handleSkillPublished(event: SkillPublishedEvent) {
        log.info("action=ai_quality_start, skillId={}", event.skillId)

        // 1. AI 품질 분석
        try {
            val componentData = event.components.map { SkillComponentData(type = it.type, content = it.content) }
            val qualityResult =
                aiAnalyzerPort.analyzeQuality(
                    AnalyzeQualityRequest(
                        skillId = event.skillId,
                        title = event.title,
                        description = event.description,
                        components = componentData,
                        tags = event.tags,
                    ),
                )

            val skill = skillRepository.findById(SkillId(event.skillId))
            if (skill != null) {
                val qualityScore =
                    QualityScore(
                        score = qualityResult.score,
                        breakdown = qualityResult.breakdown,
                    )
                val updatedSkill = skill.updateQualityScore(qualityScore)
                skillRepository.save(updatedSkill)
                log.info(
                    "action=ai_quality_complete, skillId={}, score={}",
                    event.skillId,
                    qualityResult.score,
                )
            }
        } catch (e: Exception) {
            log.error("action=ai_quality_failed, skillId={}", event.skillId, e)
        }

        // 2. 임베딩 생성 + 저장
        try {
            val text = buildEmbeddingText(event)
            val embedding = embeddingPort.generateEmbedding(text)
            if (embedding.isEmpty()) {
                log.warn("action=embedding_skipped, skillId={}, reason=empty_embedding", event.skillId)
            } else {
                embeddingPort.storeEmbedding(event.skillId, embedding)
                log.info("action=embedding_complete, skillId={}", event.skillId)
            }
        } catch (e: Exception) {
            log.error("action=embedding_failed, skillId={}", event.skillId, e)
        }
    }

    private fun buildEmbeddingText(event: SkillPublishedEvent): String {
        val parts = mutableListOf(event.title, event.description)
        if (event.tags.isNotEmpty()) {
            parts.add(event.tags.joinToString(" "))
        }
        event.components
            .sortedBy { it.type }
            .forEach { parts.add(it.content) }
        // 한국어 1글자 ≒ 1~2토큰, OpenAI 8191토큰 한계 대비 보수적 절단
        return parts.joinToString(" ").take(6000)
    }
}
