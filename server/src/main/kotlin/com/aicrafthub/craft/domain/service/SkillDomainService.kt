package com.aicrafthub.craft.domain.service

import com.aicrafthub.craft.domain.exception.InvalidSkillStateException
import com.aicrafthub.craft.domain.exception.PublishRequirementException
import com.aicrafthub.craft.domain.model.component.SkillComponent
import com.aicrafthub.craft.domain.model.shared.ComponentType
import com.aicrafthub.craft.domain.model.shared.SkillStatus
import com.aicrafthub.craft.domain.model.skill.Skill

/**
 * 스킬 도메인 서비스. 상태 전이, 게시 요구사항, 버전 관리 규칙을 담당한다.
 * 순수 도메인 로직만 포함하며 프레임워크 의존성이 없다.
 */
class SkillDomainService {
    /**
     * 상태 전이 가능 여부를 검증한다.
     * @throws InvalidSkillStateException 전이 불가능한 경우
     */
    fun validateStatusTransition(
        currentStatus: SkillStatus,
        targetStatus: SkillStatus,
    ) {
        if (!currentStatus.canTransitionTo(targetStatus)) {
            throw InvalidSkillStateException(currentStatus, targetStatus)
        }
    }

    /**
     * 게시 요구사항을 검증한다.
     * - 제목, 설명이 비어있지 않아야 함
     * - 최소 1개의 PROMPT 컴포넌트가 존재해야 함
     * @throws PublishRequirementException 요구사항 미충족 시
     */
    fun validatePublishRequirements(
        skill: Skill,
        components: List<SkillComponent>,
    ) {
        val missing = mutableListOf<String>()

        if (skill.title.isBlank()) missing.add("제목")
        if (skill.description.isBlank()) missing.add("설명")

        val hasPrompt = components.any { it.type == ComponentType.PROMPT && it.content.isNotBlank() }
        if (!hasPrompt) missing.add("Prompt 컴포넌트")

        if (missing.isNotEmpty()) {
            throw PublishRequirementException(missing)
        }
    }
}
