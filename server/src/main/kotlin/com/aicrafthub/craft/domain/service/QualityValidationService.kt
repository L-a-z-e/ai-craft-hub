package com.aicrafthub.craft.domain.service

import com.aicrafthub.craft.domain.model.component.SkillComponent
import com.aicrafthub.craft.domain.model.shared.ComponentType
import com.aicrafthub.craft.domain.model.shared.QualityScore
import com.aicrafthub.craft.domain.model.skill.Skill

/**
 * 기본 품질 검증 서비스.
 * Step 3에서는 필수 필드, 최소 길이, 구조를 기본 검증한다.
 * Step 4b에서 ai-service가 상세 AI 기반 품질 분석을 추가한다.
 */
class QualityValidationService {
    /**
     * 기본 품질 점수를 산출한다.
     */
    fun validateBasicQuality(
        skill: Skill,
        components: List<SkillComponent>,
    ): QualityScore {
        val completeness = calculateCompleteness(skill, components)
        val structure = calculateStructure(components)
        val clarity = calculateClarity(skill)

        return QualityScore.of(
            completeness = completeness,
            structure = structure,
            clarity = clarity,
        )
    }

    private fun calculateCompleteness(
        skill: Skill,
        components: List<SkillComponent>,
    ): Double {
        var score = 0.0
        var total = 0.0

        // 필수 필드
        total += 3.0
        if (skill.title.isNotBlank()) score += 1.0
        if (skill.description.isNotBlank()) score += 1.0
        if (skill.categoryId != null) score += 1.0

        // 컴포넌트
        total += 2.0
        if (components.any { it.type == ComponentType.PROMPT }) score += 1.0
        if (components.size >= 2) score += 1.0

        // 선택 항목
        total += 2.0
        if (skill.tags.isNotEmpty()) score += 1.0
        if (skill.thumbnailUrl != null) score += 1.0

        return score / total
    }

    private fun calculateStructure(components: List<SkillComponent>): Double {
        if (components.isEmpty()) return 0.0

        var score = 0.0
        var total = 0.0

        components.forEach { component ->
            total += 1.0
            if (component.content.length >= MIN_COMPONENT_LENGTH) score += 1.0
        }

        return if (total > 0) score / total else 0.0
    }

    private fun calculateClarity(skill: Skill): Double {
        var score = 0.0

        // 설명 길이
        if (skill.description.length >= MIN_DESCRIPTION_LENGTH) score += 0.5
        if (skill.description.length >= GOOD_DESCRIPTION_LENGTH) score += 0.5

        return score
    }

    companion object {
        private const val MIN_COMPONENT_LENGTH = 10
        private const val MIN_DESCRIPTION_LENGTH = 20
        private const val GOOD_DESCRIPTION_LENGTH = 100
    }
}
