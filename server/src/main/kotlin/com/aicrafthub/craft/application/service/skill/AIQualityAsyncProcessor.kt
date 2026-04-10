package com.aicrafthub.craft.application.service.skill

import com.aicrafthub.craft.application.port.outbound.skill.AIAnalyzerPort
import com.aicrafthub.craft.application.port.outbound.skill.AnalyzeQualityRequest
import com.aicrafthub.craft.application.port.outbound.skill.EmbeddingPort
import com.aicrafthub.craft.application.port.outbound.skill.SkillComponentData
import com.aicrafthub.craft.application.port.outbound.skill.SkillRepository
import com.aicrafthub.craft.domain.event.SkillPublishedEvent
import com.aicrafthub.craft.domain.model.shared.QualityScore
import com.aicrafthub.craft.domain.model.shared.SkillId
import org.slf4j.LoggerFactory
import org.springframework.scheduling.annotation.Async
import org.springframework.stereotype.Service
import org.springframework.transaction.annotation.Transactional

/**
 * AI 품질 분석 + 임베딩 생성을 비동기로 수행하는 서비스.
 * @Async와 @Transactional을 분리하여 ThreadLocal 전파 문제를 방지한다.
 */
@Service
class AIQualityAsyncProcessor(
    private val aiAnalyzerPort: AIAnalyzerPort,
    private val embeddingPort: EmbeddingPort,
    private val skillRepository: SkillRepository,
) {
    private val log = LoggerFactory.getLogger(javaClass)

    @Async("aiTaskExecutor")
    fun processAsync(event: SkillPublishedEvent) {
        analyzeQuality(event)
        generateEmbedding(event)
    }

    @Transactional
    fun analyzeQuality(event: SkillPublishedEvent) {
        log.info("action=ai_quality_start, skillId={}", event.skillId)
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
                        reasoning = qualityResult.reasoning,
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
    }

    private fun generateEmbedding(event: SkillPublishedEvent) {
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
        return parts.joinToString(" ").take(6000)
    }
}
